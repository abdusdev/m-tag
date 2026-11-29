"use client";

import { Title } from "@mantine/core";

import { RequireRole } from "@/components/RequireRole";

export default function OwnerPage() {
  return (
    <RequireRole role="OWNER">
      <Title order={2}>My vehicles</Title>
    </RequireRole>
  );
}
