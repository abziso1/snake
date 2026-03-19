import http from "./http";

export function saveScoreApi(payload) {
  return http.post("/scores", payload);
}

export function historyApi(params) {
  return http.get("/scores/me", { params });
}

export function leaderboardApi(params) {
  return http.get("/leaderboard", { params });
}
