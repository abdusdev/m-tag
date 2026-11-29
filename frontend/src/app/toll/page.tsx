"use client";

import { Alert, Button, Card, Group, Stack, Text, TextInput, Title } from "@mantine/core";
import { isNotEmpty, useForm } from "@mantine/form";
import { useState } from "react";

import { StatusBadge } from "@/components/StatusBadge";
import { postJson } from "@/lib/api";
import { money } from "@/lib/format";
import type { Toll } from "@/lib/types";

function ScanResult({ toll }: { toll: Toll }) {
  const paid = toll.status === "PAID";
  return (
    <Card withBorder>
      <Stack gap="xs">
        <Group justify="space-between">
          <Title order={3}>{toll.registrationNumber}</Title>
          <StatusBadge status={toll.status} />
        </Group>
        <Text>
          {toll.category} toll: <b>{money(toll.amount)}</b>
        </Text>
        <Alert color={paid ? "teal" : "yellow"}>
          {paid
            ? "Paid from the owner's wallet. The car may pass."
            : "Balance too low. Recorded as unpaid. The car may pass."}
        </Alert>
      </Stack>
    </Card>
  );
}

export default function TollScanPage() {
  const [toll, setToll] = useState<Toll>();
  const [error, setError] = useState<string>();
  const [busy, setBusy] = useState(false);
  const form = useForm({
    initialValues: { tagId: "" },
    validate: { tagId: isNotEmpty("Tag ID is required") },
  });

  async function scan(values: typeof form.values) {
    setBusy(true);
    setToll(undefined);
    setError(undefined);
    try {
      setToll(await postJson<Toll>("/toll/scan", values));
    } catch (failure) {
      setError(failure instanceof Error ? failure.message : "Scan failed");
    } finally {
      setBusy(false);
    }
  }

  return (
    <Stack maw={520}>
      <Title order={2}>Toll scan</Title>
      <form onSubmit={form.onSubmit(scan)}>
        <Group align="flex-start">
          <TextInput
            aria-label="Tag ID"
            placeholder="TAG-..."
            flex={1}
            {...form.getInputProps("tagId")}
          />
          <Button type="submit" loading={busy}>
            Scan
          </Button>
        </Group>
      </form>
      {error && <Alert color="red">{error}</Alert>}
      {toll && <ScanResult toll={toll} />}
    </Stack>
  );
}
