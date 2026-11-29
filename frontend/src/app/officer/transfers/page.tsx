"use client";

import { Stack } from "@mantine/core";

import { type Column, DataTable } from "@/components/DataTable";
import { DecisionButtons } from "@/components/DecisionButtons";
import { PageHeader } from "@/components/PageHeader";
import { RegistrationPlate } from "@/components/RegistrationPlate";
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
    {
      header: "Vehicle",
      cell: (transfer) => <RegistrationPlate number={transfer.registrationNumber} />,
    },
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
    <Stack gap="lg">
      <PageHeader
        title="Pending transfers"
        description="A transfer can be approved after the buyer has accepted it."
      />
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
