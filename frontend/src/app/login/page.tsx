"use client";

import { Button, PasswordInput, Stack } from "@mantine/core";
import { isNotEmpty, useForm } from "@mantine/form";

import { AuthCard } from "@/components/AuthCard";
import { CnicInput } from "@/components/CnicInput";
import { useStartSession } from "@/lib/useStartSession";

export default function LoginPage() {
  const { start, busy } = useStartSession("/auth/login");
  const form = useForm({
    initialValues: { cnic: "", password: "" },
    validate: {
      cnic: isNotEmpty("CNIC is required"),
      password: isNotEmpty("Password is required"),
    },
  });

  return (
    <AuthCard
      title="Log in"
      subtitle="Owners and excise officers sign in with their CNIC."
      question="New vehicle owner?"
      link={{ href: "/signup", label: "Create an account" }}
    >
      <form onSubmit={form.onSubmit(start)}>
        <Stack>
          <CnicInput
            label="CNIC"
            autoComplete="username"
            {...form.getInputProps("cnic")}
            onChange={(cnic) => form.setFieldValue("cnic", cnic)}
          />
          <PasswordInput
            label="Password"
            autoComplete="current-password"
            {...form.getInputProps("password")}
          />
          <Button type="submit" loading={busy}>
            Log in
          </Button>
        </Stack>
      </form>
    </AuthCard>
  );
}
