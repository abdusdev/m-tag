"use client";

import { Button, Group, NumberInput } from "@mantine/core";
import { useForm } from "@mantine/form";
import { useState } from "react";

import { postJson } from "@/lib/api";
import { showError, showSuccess } from "@/lib/notify";

export function TopUpForm({ onDone }: { onDone: () => void }) {
  const [busy, setBusy] = useState(false);
  const form = useForm<{ amount: number | string }>({
    initialValues: { amount: "" },
    validate: {
      amount: (value) => (Number(value) > 0 ? null : "Enter an amount above zero"),
    },
  });

  async function submit({ amount }: { amount: number | string }) {
    setBusy(true);
    try {
      await postJson("/wallet/topup", { amount: Number(amount) });
      showSuccess("Wallet topped up");
      form.reset();
      onDone();
    } catch (error) {
      showError(error);
    } finally {
      setBusy(false);
    }
  }

  return (
    <form onSubmit={form.onSubmit(submit)}>
      <Group align="flex-start">
        <NumberInput
          aria-label="Amount"
          placeholder="Amount in rupees"
          min={1}
          decimalScale={2}
          hideControls
          {...form.getInputProps("amount")}
        />
        <Button type="submit" loading={busy}>
          Top up
        </Button>
      </Group>
    </form>
  );
}
