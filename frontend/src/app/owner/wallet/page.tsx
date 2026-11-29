"use client";

import { Card, SimpleGrid, Stack, Text, Title } from "@mantine/core";

import { type Column, DataTable } from "@/components/DataTable";
import { PageHeader } from "@/components/PageHeader";
import { RegistrationPlate } from "@/components/RegistrationPlate";
import { RequireRole } from "@/components/RequireRole";
import { StatusBadge } from "@/components/StatusBadge";
import { label, money } from "@/lib/format";
import type { Toll, Wallet } from "@/lib/types";
import { useApi } from "@/lib/useApi";

import classes from "./page.module.css";
import { TopUpForm } from "./TopUpForm";

const columns: Column<Toll>[] = [
  { header: "Time", cell: (toll) => new Date(toll.time).toLocaleString() },
  { header: "Vehicle", cell: (toll) => <RegistrationPlate number={toll.registrationNumber} /> },
  { header: "Plaza", cell: (toll) => toll.plazaName },
  { header: "Category", cell: (toll) => label(toll.category) },
  { header: "Amount", cell: (toll) => <b>{money(toll.amount)}</b> },
  { header: "Status", cell: (toll) => <StatusBadge status={toll.status} /> },
];

function MyWallet() {
  const wallet = useApi<Wallet>("/wallet");
  const history = useApi<Toll[]>("/toll/history");

  return (
    <Stack gap="lg">
      <PageHeader
        title="Wallet"
        description="Tolls for your vehicles are paid from here. The money stays yours when you sell a car."
      />
      <SimpleGrid cols={{ base: 1, md: 2 }}>
        <Card className={classes.balance} padding="xl">
          <Text className={classes.caption}>Wallet {wallet.data?.walletId} balance</Text>
          <Title order={1} fz={48}>
            {wallet.data ? money(wallet.data.balance) : "..."}
          </Title>
        </Card>
        <Card>
          <Title order={4} mb="sm">
            Add money
          </Title>
          <TopUpForm onDone={wallet.reload} />
        </Card>
      </SimpleGrid>
      <Title order={3}>Toll history</Title>
      <DataTable
        rows={history.data}
        columns={columns}
        empty="No tolls yet. They appear here when your tag is scanned."
      />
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
