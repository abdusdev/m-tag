"use client";

import { Alert, Button, Card, Group, Select, Stack, Text, TextInput, Title } from "@mantine/core";
import { isNotEmpty, useForm } from "@mantine/form";
import { useState } from "react";

import { StatusBadge } from "@/components/StatusBadge";
import { postJson } from "@/lib/api";
import { money } from "@/lib/format";
import type { Toll, TollPlaza } from "@/lib/types";
import { useApi } from "@/lib/useApi";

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
          {toll.category} toll at {toll.plazaName}: <b>{money(toll.amount)}</b>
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
  const plazas = useApi<TollPlaza[]>("/toll/plazas");
  const form = useForm<{ tagId: string; plazaId: string | null }>({
    initialValues: { tagId: "", plazaId: null },
    validate: {
      tagId: isNotEmpty("Tag ID is required"),
      plazaId: isNotEmpty("Choose a toll plaza"),
    },
  });
  const plazaOptions = (plazas.data ?? []).map((plaza) => ({
    value: String(plaza.id),
    label: `${plaza.name} (${plaza.location})`,
  }));

  async function scan(values: { tagId: string; plazaId: string | null }) {
    setBusy(true);
    setToll(undefined);
    setError(undefined);
    try {
      const body = { tagId: values.tagId, plazaId: Number(values.plazaId) };
      setToll(await postJson<Toll>("/toll/scan", body));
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
        <Select
          label="Toll plaza"
          placeholder="Choose the plaza"
          mb="sm"
          data={plazaOptions}
          {...form.getInputProps("plazaId")}
        />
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
