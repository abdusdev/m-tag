"use client";

import { Stack, Title } from "@mantine/core";

import { type Column, DataTable } from "@/components/DataTable";
import { DecisionButtons } from "@/components/DecisionButtons";
import { RequireRole } from "@/components/RequireRole";
import type { Vehicle } from "@/lib/types";
import { useApi } from "@/lib/useApi";

function PendingVehicles() {
  const { data, reload } = useApi<Vehicle[]>("/vehicles/pending");
  const columns: Column<Vehicle>[] = [
    { header: "Registration", cell: (vehicle) => vehicle.registrationNumber },
    { header: "Owner", cell: (vehicle) => vehicle.ownerName },
    { header: "Category", cell: (vehicle) => vehicle.category },
    { header: "Chassis", cell: (vehicle) => vehicle.chassisNumber },
    { header: "Engine", cell: (vehicle) => vehicle.engineNumber },
    {
      header: "Decision",
      cell: (vehicle) => <DecisionButtons path={`/vehicles/${vehicle.id}`} onDone={reload} />,
    },
  ];

  return (
    <Stack>
      <Title order={2}>Pending vehicles</Title>
      <DataTable rows={data} columns={columns} empty="No vehicles are waiting." />
    </Stack>
  );
}

export default function OfficerPage() {
  return (
    <RequireRole role="OFFICER">
      <PendingVehicles />
    </RequireRole>
  );
}
