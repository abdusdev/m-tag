"use client";

import { Stack, Text, Title } from "@mantine/core";

import { type Column, DataTable } from "@/components/DataTable";
import { DecisionButtons } from "@/components/DecisionButtons";
import { RequireRole } from "@/components/RequireRole";
import { StatusBadge } from "@/components/StatusBadge";
import type { Transfer } from "@/lib/types";
import { useApi } from "@/lib/useApi";

function PendingTransfers() {
  const { data, reload } = useApi<Transfer[]>("/transfers");
  const open = data?.filter(
    (transfer) => transfer.status === "PENDING" || transfer.status === "ACCEPTED",
  );
  const columns: Column<Transfer>[] = [
    { header: "Vehicle", cell: (transfer) => transfer.registrationNumber },
    { header: "Seller", cell: (transfer) => transfer.sellerName },
    { header: "Buyer", cell: (transfer) => transfer.buyerName },
    { header: "Status", cell: (transfer) => <StatusBadge status={transfer.status} /> },
    {
      header: "Decision",
      cell: (transfer) => (
        <DecisionButtons
          path={`/transfers/${transfer.id}`}
          canApprove={transfer.status === "ACCEPTED"}
          onDone={reload}
        />
      ),
    },
  ];

  return (
    <Stack>
      <Title order={2}>Pending transfers</Title>
      <Text size="sm" c="dimmed">
        A transfer can be approved after the buyer has accepted it.
      </Text>
      <DataTable rows={open} columns={columns} empty="No transfers are waiting." />
    </Stack>
  );
}

export default function OfficerTransfersPage() {
  return (
    <RequireRole role="OFFICER">
      <PendingTransfers />
    </RequireRole>
  );
}
