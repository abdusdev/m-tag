"use client";

import { Stack, Title } from "@mantine/core";

import { type Column, DataTable } from "@/components/DataTable";
import { RequireRole } from "@/components/RequireRole";
import { StatusBadge } from "@/components/StatusBadge";
import { useSession } from "@/lib/session";
import type { Transfer, Vehicle } from "@/lib/types";
import { useApi } from "@/lib/useApi";

import { AcceptButton } from "./AcceptButton";
import { RequestTransferForm } from "./RequestTransferForm";

function MyTransfers() {
  const cnic = useSession()?.cnic;
  const transfers = useApi<Transfer[]>("/transfers");
  const vehicles = useApi<Vehicle[]>("/vehicles/mine");

  function reload() {
    transfers.reload();
    vehicles.reload();
  }

  const columns: Column<Transfer>[] = [
    { header: "Vehicle", cell: (transfer) => transfer.registrationNumber },
    { header: "Seller", cell: (transfer) => transfer.sellerName },
    { header: "Buyer", cell: (transfer) => transfer.buyerName },
    { header: "Status", cell: (transfer) => <StatusBadge status={transfer.status} /> },
    {
      header: "Action",
      cell: (transfer) =>
        transfer.status === "PENDING" && transfer.buyerCnic === cnic ? (
          <AcceptButton transferId={transfer.id} onDone={reload} />
        ) : (
          "-"
        ),
    },
  ];

  return (
    <Stack>
      <Title order={2}>Transfers</Title>
      <RequestTransferForm vehicles={vehicles.data ?? []} onSent={reload} />
      <DataTable rows={transfers.data} columns={columns} empty="No transfers yet." />
    </Stack>
  );
}

export default function TransfersPage() {
  return (
    <RequireRole role="OWNER">
      <MyTransfers />
    </RequireRole>
  );
}
