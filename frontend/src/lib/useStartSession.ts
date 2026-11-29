import { useRouter } from "next/navigation";
import { useEffect, useState } from "react";

import { postJson } from "@/lib/api";
import { showError } from "@/lib/notify";
import { homeFor, saveSession, type Session, useSession } from "@/lib/session";

/**
 * Used by the login and sign-up pages: sends the form, keeps the session and opens the user's
 * area. Someone already signed in is sent there at once.
 */
export function useStartSession(path: "/auth/login" | "/auth/signup") {
  const router = useRouter();
  const session = useSession();
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    if (session) {
      router.replace(homeFor(session.role));
    }
  }, [session, router]);

  async function start(body: object) {
    setBusy(true);
    try {
      saveSession(await postJson<Session>(path, body));
    } catch (error) {
      showError(error);
    } finally {
      setBusy(false);
    }
  }

  return { start, busy };
}
