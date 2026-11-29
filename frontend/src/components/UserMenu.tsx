"use client";

import { Avatar, Button, Group, Text } from "@mantine/core";
import { IconLogout } from "@tabler/icons-react";
import Link from "next/link";
import { useRouter } from "next/navigation";

import { postJson } from "@/lib/api";
import { label } from "@/lib/format";
import { clearSession, useSession } from "@/lib/session";

/** The right side of the header: who is signed in, or the ways to sign in. */
export function UserMenu() {
  const router = useRouter();
  const session = useSession();

  async function logOut() {
    // The browser signs out even when the backend cannot be reached
    await postJson("/auth/logout").catch(() => undefined);
    clearSession();
    router.push("/login");
  }

  if (session === undefined) {
    return null;
  }
  if (session === null) {
    return (
      <Group gap="xs" wrap="nowrap">
        <Button component={Link} href="/login" size="sm" variant="subtle">
          Log in
        </Button>
        <Button component={Link} href="/signup" size="sm">
          Sign up
        </Button>
      </Group>
    );
  }
  return (
    <Group wrap="nowrap" gap="sm">
      <Avatar name={session.name} color="motorway" radius="xl" />
      <div>
        <Text size="sm" fw={700} lh={1.2} visibleFrom="sm">
          {session.name}
        </Text>
        <Text size="xs" c="dimmed" visibleFrom="sm">
          {session.role === "OFFICER" ? "Excise officer" : label(session.role)}
        </Text>
      </div>
      <Button variant="default" size="sm" leftSection={<IconLogout size={16} />} onClick={logOut}>
        Log out
      </Button>
    </Group>
  );
}
