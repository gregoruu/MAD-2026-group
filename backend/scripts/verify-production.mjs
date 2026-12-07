import assert from "node:assert/strict";

// Explicitly opt-in: this script makes real requests and consumes production quota.
// Run from the repository root: node backend/scripts/verify-production.mjs
const baseUrl = "https://movara-tmdb-proxy-production.movara.workers.dev";
const releasedBy = new Date().toISOString().slice(0, 10);
const cases = [];
const add = (name, path, status, check, method = "GET") =>
  cases.push({ name, path, status, check, method });

function moviePage(body) {
  assert.equal(body.page, 1);
  assert.ok(Number.isInteger(body.total_results) && body.total_results > 0);
  assert.ok(Array.isArray(body.results) && body.results.length > 0);
  for (const movie of body.results) {
    assert.ok(Number.isInteger(movie.id) && movie.id > 0);
    assert.ok(typeof movie.title === "string" && movie.title.length > 0);
  }
  return `page=${body.page}; results=${body.results.length}; total_results=${body.total_results}`;
}

add("Search", "/search/movie?query=Inception&page=1", 200, (body) => {
  const summary = moviePage(body);
  assert.ok(body.results.some((movie) => movie.id === 27205 && movie.title === "Inception"));
  return summary + "; Inception (27205) present";
});
add("Trending", "/trending/movie/week?page=1", 200, moviePage);
add("Discover genre", "/discover/movie?sort_by=popularity.desc&with_genres=28&page=1", 200, (body) => {
  const summary = moviePage(body);
  assert.ok(body.results.every((movie) => movie.genre_ids.includes(28)));
  return summary + "; all results include Action (28)";
});
add("Discover recommendation filters",
  `/discover/movie?sort_by=vote_average.desc&vote_average.gte=6&vote_count.gte=100&primary_release_date.lte=${releasedBy}&page=1`,
  200, (body) => {
    const summary = moviePage(body);
    assert.ok(body.results.every((movie) => movie.vote_average >= 6 &&
      movie.vote_count >= 100 && movie.release_date <= releasedBy));
    return summary + "; rating, vote count and release-date filters respected";
  });
// Isolate each option so an outdated deployment cannot hide behind generic 400s.
for (const [name, query] of [
  ["Discover most-voted sorting", "sort_by=vote_count.desc"],
  ["Discover highest-rated sorting", "sort_by=vote_average.desc"],
  ["Discover minimum rating", "vote_average.gte=6"],
  ["Discover minimum votes", "vote_count.gte=100"],
  ["Discover release cutoff", `primary_release_date.lte=${releasedBy}`],
]) {
  add(name, "/discover/movie?" + query + "&page=1", 200, moviePage);
}
add("Recommendations", "/movie/27205/recommendations?page=1", 200, moviePage);
add("Movie Details with credits", "/movie/27205?append_to_response=credits", 200, (body) => {
  assert.equal(body.id, 27205);
  assert.equal(body.title, "Inception");
  assert.ok(body.genres.length > 0);
  assert.ok(body.credits.cast.length > 0);
  assert.ok(body.credits.crew.some((person) =>
    person.job === "Director" && person.name === "Christopher Nolan"));
  return `Inception (27205); genres=${body.genres.length}; cast=${body.credits.cast.length}; director=Christopher Nolan`;
});

for (const [name, path] of [
  ["Empty search", "/search/movie?query="],
  ["Whitespace search", "/search/movie?query=%20%20"],
  ["Search over 100 characters", "/search/movie?query=" + "a".repeat(101)],
  ["Page zero", "/trending/movie/week?page=0"],
  ["Page above 500", "/trending/movie/week?page=501"],
  ["Fractional page", "/trending/movie/week?page=1.5"],
  ["Duplicate parameter", "/trending/movie/week?page=1&page=2"],
  ["Client API key", "/search/movie?query=Inception&api_key=verification-dummy"],
  ["Unsupported parameter", "/movie/27205?session_id=verification-dummy"],
  ["Parameter on wrong endpoint", "/movie/27205?page=1"],
  ["Unsupported credits expansion", "/movie/27205?append_to_response=videos"],
  ["Unsupported discover sort", "/discover/movie?sort_by=release_date.desc"],
  ["Multiple genres", "/discover/movie?with_genres=28,12"],
  ["Rating above ten", "/discover/movie?vote_average.gte=11"],
  ["Invalid date", "/discover/movie?primary_release_date.lte=2026-02-30"],
]) {
  add(name, path, 400, (body) => {
    const parameter = new URL(path, baseUrl).searchParams.keys().next().value;
    if (name === "Rating above ten" || name === "Invalid date") {
      assert.equal(body.status_message, `Query parameter "${parameter}" has a value that is not allowed.`);
    } else {
      assert.match(body.status_message, /Query parameter/);
    }
    return body.status_message;
  });
}
for (const path of ["/", "/account", "/authentication/token/new", "/search/tv", "/movie/abc", "/movie/0"]) {
  add("Unsupported path " + path, path, 404, (body) => {
    assert.equal(body.status_message, "This path is not available through the proxy.");
    return body.status_message;
  });
}
add("Unsupported method", "/search/movie?query=Inception", 405, (body, response) => {
  assert.equal(response.headers.get("allow"), "GET");
  assert.equal(body.status_message, "Only GET requests are allowed.");
  return body.status_message + " Allow: GET";
}, "POST");
add("Upstream missing movie", "/movie/999999999", 404, (body) => {
  assert.equal(body.status_code, 34);
  assert.ok(typeof body.status_message === "string" && body.status_message.length > 0);
  return `TMDB status_code=${body.status_code}; ${body.status_message}`;
});

console.log(JSON.stringify({ startedAt: new Date().toISOString(), baseUrl, cases: cases.length }));
let failures = 0;
// Sequential requests keep the live check small and avoid concurrent production load.
for (const test of cases) {
  let response;
  let body;
  try {
    response = await fetch(baseUrl + test.path, {
      method: test.method,
      headers: { Accept: "application/json" },
      redirect: "error",
      signal: AbortSignal.timeout(15000),
    });
    body = await response.json();
    assert.equal(response.status, test.status, "Unexpected HTTP status");
    assert.match(response.headers.get("content-type") ?? "", /application\/json/i);
    const summary = test.check(body, response);
    console.log(JSON.stringify({
      result: "PASS", name: test.name, method: test.method, path: test.path,
      expectedStatus: test.status, actualStatus: response.status, summary,
    }));
  } catch (error) {
    failures++;
    console.log(JSON.stringify({
      result: "FAIL", name: test.name, method: test.method, path: test.path,
      expectedStatus: test.status, actualStatus: response?.status ?? null,
      error: error.message, responseMessage: body?.status_message ?? null,
    }));
  }
}
console.log(JSON.stringify({
  finishedAt: new Date().toISOString(), passed: cases.length - failures, failed: failures,
}));
process.exitCode = failures ? 1 : 0;
