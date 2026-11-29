"use client";

import { Button, PasswordInput, Stack, TextInput } from "@mantine/core";
import { hasLength, isNotEmpty, matches, matchesField, useForm } from "@mantine/form";

import { AuthCard } from "@/components/AuthCard";
import { CnicInput } from "@/components/CnicInput";
import { useStartSession } from "@/lib/useStartSession";

export default function SignUpPage() {
  const { start, busy } = useStartSession("/auth/signup");
  const form = useForm({
    initialValues: { name: "", cnic: "", password: "", confirmation: "" },
    validate: {
      name: isNotEmpty("Name is required"),
      cnic: matches(/^\d{5}-\d{7}-\d$/, "Enter all 13 digits of your CNIC"),
      password: hasLength({ min: 8, max: 64 }, "Password must be 8 to 64 characters"),
      confirmation: matchesField("password", "The passwords do not match"),
    },
  });

  return (
    <AuthCard
      title="Create an account"
      subtitle="For vehicle owners. Excise officer accounts are created by the system."
      question="Already have an account?"
      link={{ href: "/login", label: "Log in" }}
    >
      <form onSubmit={form.onSubmit(({ name, cnic, password }) => start({ name, cnic, password }))}>
        <Stack>
          <TextInput label="Full name" autoComplete="name" {...form.getInputProps("name")} />
          <CnicInput
            label="CNIC"
            autoComplete="username"
            {...form.getInputProps("cnic")}
            onChange={(cnic) => form.setFieldValue("cnic", cnic)}
          />
          <PasswordInput
            label="Password"
            description="At least 8 characters"
            autoComplete="new-password"
            {...form.getInputProps("password")}
          />
          <PasswordInput
            label="Confirm password"
            autoComplete="new-password"
            {...form.getInputProps("confirmation")}
          />
          <Button type="submit" loading={busy}>
            Sign up
          </Button>
        </Stack>
      </form>
    </AuthCard>
  );
}
