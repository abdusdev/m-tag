"use client";

import { Card, Stack, Text, Title } from "@mantine/core";

import { type Column, DataTable } from "@/components/DataTable";
import { RequireRole } from "@/components/RequireRole";
import { StatusBadge } from "@/components/StatusBadge";
import { money } from "@/lib/format";
import type { Toll, Wallet } from "@/lib/types";
import { useApi } from "@/lib/useApi";

import { TopUpForm } from "./TopUpForm";

const columns: Column<Toll>[] = [
  { header: "Time", cell: (toll) => new Date(toll.time).toLocaleString() },
  { header: "Vehicle", cell: (toll) => toll.registrationNumber },
  { header: "Plaza", cell: (toll) => toll.plazaName },
  { header: "Category", cell: (toll) => toll.category },
  { header: "Amount", cell: (toll) => money(toll.amount) },
  { header: "Status", cell: (toll) => <StatusBadge status={toll.status} /> },
];

function MyWallet() {
  const wallet = useApi<Wallet>("/wallet");
  const history = useApi<Toll[]>("/toll/history");

  return (
    <Stack>
      <Title order={2}>Wallet</Title>
      <Card withBorder>
        <Stack>
          <div>
            <Text size="sm" c="dimmed">
              Wallet {wallet.data?.walletId} balance
            </Text>
            <Title order={1} c="teal">
              {wallet.data ? money(wallet.data.balance) : "..."}
            </Title>
          </div>
          <TopUpForm onDone={wallet.reload} />
        </Stack>
      </Card>
      <Title order={4}>Toll history</Title>
      <DataTable rows={history.data} columns={columns} empty="No tolls yet." />
    </Stack>
  );
}

export default function WalletPage() {
  return (
    <RequireRole role="OWNER">
      <MyWallet />
    </RequireRole>
  );
}
