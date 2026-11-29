"use client";

import { Button, Chip, Group, NumberInput, Stack } from "@mantine/core";
import { useForm } from "@mantine/form";
import { useState } from "react";

import { postJson } from "@/lib/api";
import { money } from "@/lib/format";
import { showError, showSuccess } from "@/lib/notify";

const quickAmounts = [500, 1000, 5000];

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
      <Stack gap="sm">
        <Group gap="xs">
          {quickAmounts.map((amount) => (
            <Chip
              key={amount}
              checked={form.values.amount === amount}
              onChange={() => form.setFieldValue("amount", amount)}
            >
              {money(amount)}
            </Chip>
          ))}
        </Group>
        <Group align="flex-start">
          <NumberInput
            aria-label="Amount"
            placeholder="Or type an amount"
            min={1}
            decimalScale={2}
            hideControls
            flex={1}
            {...form.getInputProps("amount")}
          />
          <Button type="submit" loading={busy}>
            Top up
          </Button>
        </Group>
      </Stack>
    </form>
  );
}
