import http from "./http";
import { mockAddUsageSeconds, mockGetUser } from "../mock/db";

const useMock = import.meta.env.VITE_USE_MOCK !== "false";

export async function getUser() {
  if (useMock) {
    return mockGetUser();
  }
  return http.get("/user");
}

export async function addUsageSeconds(seconds) {
  if (useMock) {
    return mockAddUsageSeconds(seconds);
  }
  return http.post("/user/usage", { seconds });
}
