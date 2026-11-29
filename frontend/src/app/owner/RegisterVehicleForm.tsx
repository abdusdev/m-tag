"use client";

import { Button, Card, Select, SimpleGrid, Stack, TextInput, Title } from "@mantine/core";
import { isNotEmpty, useForm } from "@mantine/form";
import { useState } from "react";

import { postJson } from "@/lib/api";
import { showError, showSuccess } from "@/lib/notify";

const categories = [
  { value: "CAR", label: "Car" },
  { value: "TRUCK", label: "Truck" },
  { value: "BUS", label: "Bus" },
];

export function RegisterVehicleForm({ onSaved }: { onSaved: () => void }) {
  const [busy, setBusy] = useState(false);
  const form = useForm({
    initialValues: {
      registrationNumber: "",
      chassisNumber: "",
      engineNumber: "",
      category: "CAR",
    },
    validate: {
      registrationNumber: isNotEmpty("Registration number is required"),
      chassisNumber: isNotEmpty("Chassis number is required"),
      engineNumber: isNotEmpty("Engine number is required"),
      category: isNotEmpty("Category is required"),
    },
  });

  async function submit(values: typeof form.values) {
    setBusy(true);
    try {
      await postJson("/vehicles", values);
      showSuccess("Vehicle submitted for approval");
      form.reset();
      onSaved();
    } catch (error) {
      showError(error);
    } finally {
      setBusy(false);
    }
  }

  return (
    <Card>
      <form onSubmit={form.onSubmit(submit)}>
        <Stack>
          <Title order={4}>Register a vehicle</Title>
          <SimpleGrid cols={{ base: 1, sm: 2 }}>
            <TextInput label="Registration number" {...form.getInputProps("registrationNumber")} />
            <Select
              label="Category"
              data={categories}
              allowDeselect={false}
              {...form.getInputProps("category")}
            />
            <TextInput label="Chassis number" {...form.getInputProps("chassisNumber")} />
            <TextInput label="Engine number" {...form.getInputProps("engineNumber")} />
          </SimpleGrid>
          <Button type="submit" loading={busy} w="fit-content">
            Submit for approval
          </Button>
        </Stack>
      </form>
    </Card>
  );
}
