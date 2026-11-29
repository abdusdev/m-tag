"use client";

import { Button, Card, Group, Stack, Text, Title } from "@mantine/core";
import Link from "next/link";

import { homeFor, useSession } from "@/lib/session";

export default function HomePage() {
  const session = useSession();

  return (
    <Stack>
      <Title order={2}>{session ? `Welcome, ${session.name}` : "Welcome"}</Title>
      <Card withBorder>
        <Stack>
          <Text>Vehicle registration, ownership transfer, wallet and toll in one place.</Text>
          {session && (
            <Button component={Link} href={homeFor(session.role)} w="fit-content">
              Go to my area
            </Button>
          )}
          {session === null && (
            <Group>
              <Button component={Link} href="/login">
                Log in
              </Button>
              <Button component={Link} href="/signup" variant="light">
                Create an account
              </Button>
            </Group>
          )}
        </Stack>
      </Card>
    </Stack>
  );
}
