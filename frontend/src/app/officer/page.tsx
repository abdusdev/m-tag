"use client";

import { Title } from "@mantine/core";

import { RequireRole } from "@/components/RequireRole";

export default function OfficerPage() {
  return (
    <RequireRole role="OFFICER">
      <Title order={2}>Pending vehicles</Title>
    </RequireRole>
  );
}
