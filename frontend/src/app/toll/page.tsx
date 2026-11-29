"use client";

import { Alert, Button, Card, Select, SimpleGrid, Stack, TextInput } from "@mantine/core";
import { isNotEmpty, useForm } from "@mantine/form";
import { IconScan } from "@tabler/icons-react";
import { useState } from "react";

import { EmptyState } from "@/components/EmptyState";
import { PageHeader } from "@/components/PageHeader";
import { postJson } from "@/lib/api";
import type { Toll, TollPlaza } from "@/lib/types";
import { useApi } from "@/lib/useApi";

import { ScanResult } from "./ScanResult";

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
    <Stack gap="lg">
      <PageHeader
        title="Toll booth (demo)"
        description="Stands in for the reader at a toll plaza. A real one reads the tag by itself; here you choose the plaza and type the tag ID."
      />
      <SimpleGrid cols={{ base: 1, md: 2 }}>
        <Card>
          <form onSubmit={form.onSubmit(scan)}>
            <Stack>
              <Select
                label="Toll plaza"
                placeholder="Choose the plaza"
                data={plazaOptions}
                {...form.getInputProps("plazaId")}
              />
              <TextInput label="Tag ID" placeholder="TAG-..." {...form.getInputProps("tagId")} />
              <Button type="submit" loading={busy} leftSection={<IconScan size={18} />}>
                Scan tag
              </Button>
              {error && <Alert color="red">{error}</Alert>}
            </Stack>
          </form>
        </Card>
        {toll ? (
          <ScanResult toll={toll} />
        ) : (
          <EmptyState icon={<IconScan />} message="The result of the scan appears here." />
        )}
      </SimpleGrid>
    </Stack>
  );
}
