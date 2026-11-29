import { useMemo, useSyncExternalStore } from "react";

export type Role = "OWNER" | "OFFICER";

export type Session = { token: string; name: string; cnic: string; role: Role };

const KEY = "plate.session";
const listeners = new Set<() => void>();

function readRaw(): string | null {
  return window.localStorage.getItem(KEY);
}

function changed() {
  listeners.forEach((listener) => listener());
}

function subscribe(listener: () => void) {
  listeners.add(listener);
  window.addEventListener("storage", listener);
  return () => {
    listeners.delete(listener);
    window.removeEventListener("storage", listener);
  };
}

export function readSession(): Session | null {
  const raw = readRaw();
  return raw ? (JSON.parse(raw) as Session) : null;
}

export function saveSession(session: Session) {
  window.localStorage.setItem(KEY, JSON.stringify(session));
  changed();
}

export function clearSession() {
  window.localStorage.removeItem(KEY);
  changed();
}

/** `undefined` while the page is still loading, `null` when signed out. */
export function useSession(): Session | null | undefined {
  const raw = useSyncExternalStore<string | null | undefined>(subscribe, readRaw, () => undefined);
  return useMemo(() => (raw ? (JSON.parse(raw) as Session) : (raw as null | undefined)), [raw]);
}

export function homeFor(role: Role) {
  return role === "OWNER" ? "/owner" : "/officer";
}
