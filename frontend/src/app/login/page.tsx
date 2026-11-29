"use client";

import { Button, Card, Center, PasswordInput, Stack, Text, TextInput, Title } from "@mantine/core";
import { useForm } from "@mantine/form";
import { useRouter } from "next/navigation";
import { useState } from "react";

import { postJson } from "@/lib/api";
import { showError } from "@/lib/notify";
import { homeFor, saveSession, type Session } from "@/lib/session";

export default function LoginPage() {
  const router = useRouter();
  const [busy, setBusy] = useState(false);
  const form = useForm({
    initialValues: { cnic: "", password: "" },
    validate: {
      cnic: (value) => (value.trim() ? null : "CNIC is required"),
      password: (value) => (value ? null : "Password is required"),
    },
  });

  async function logIn(values: typeof form.values) {
    setBusy(true);
    try {
      const session = await postJson<Session>("/auth/login", values);
      saveSession(session);
      router.push(homeFor(session.role));
    } catch (error) {
      showError(error);
    } finally {
      setBusy(false);
    }
  }

  return (
    <Center mt="xl">
      <Card withBorder w={380} maw="100%">
        <form onSubmit={form.onSubmit(logIn)}>
          <Stack>
            <Title order={2}>Log in</Title>
            <Text size="sm" c="dimmed">
              Owners and excise officers sign in with their CNIC.
            </Text>
            <TextInput label="CNIC" placeholder="11111-1111111-1" {...form.getInputProps("cnic")} />
            <PasswordInput label="Password" {...form.getInputProps("password")} />
            <Button type="submit" loading={busy}>
              Log in
            </Button>
          </Stack>
        </form>
      </Card>
    </Center>
  );
}
