"use client";

import { Button, Card, Select, SimpleGrid, Stack, Title } from "@mantine/core";
import { isNotEmpty, useForm } from "@mantine/form";
import { useState } from "react";

import { CnicInput } from "@/components/CnicInput";
import { postJson } from "@/lib/api";
import { showError, showSuccess } from "@/lib/notify";
import type { Vehicle } from "@/lib/types";

export function RequestTransferForm({
  vehicles,
  onSent,
}: {
  vehicles: Vehicle[];
  onSent: () => void;
}) {
  const [busy, setBusy] = useState(false);
  const form = useForm<{ vehicleId: string | null; buyerCnic: string }>({
    initialValues: { vehicleId: null, buyerCnic: "" },
    validate: {
      vehicleId: isNotEmpty("Choose a vehicle"),
      buyerCnic: isNotEmpty("Buyer CNIC is required"),
    },
  });
  const options = vehicles
    .filter((vehicle) => vehicle.status === "APPROVED")
    .map((vehicle) => ({ value: String(vehicle.id), label: vehicle.registrationNumber }));

  async function submit(values: { vehicleId: string | null; buyerCnic: string }) {
    setBusy(true);
    try {
      await postJson("/transfers", {
        vehicleId: Number(values.vehicleId),
        buyerCnic: values.buyerCnic,
      });
      showSuccess("Transfer requested. The buyer must now accept it.");
      form.reset();
      onSent();
    } catch (error) {
      showError(error);
    } finally {
      setBusy(false);
    }
  }

  return (
    <Card withBorder>
      <form onSubmit={form.onSubmit(submit)}>
        <Stack>
          <Title order={4}>Sell a vehicle</Title>
          <SimpleGrid cols={{ base: 1, sm: 2 }}>
            <Select
              label="Vehicle"
              placeholder={options.length ? "Choose" : "No approved vehicle yet"}
              data={options}
              {...form.getInputProps("vehicleId")}
            />
            <CnicInput
              label="Buyer CNIC"
              {...form.getInputProps("buyerCnic")}
              onChange={(cnic) => form.setFieldValue("buyerCnic", cnic)}
            />
          </SimpleGrid>
          <Button type="submit" loading={busy} w="fit-content">
            Request transfer
          </Button>
        </Stack>
      </form>
    </Card>
  );
}
