"use client";

import { Stack } from "@mantine/core";

import { type Column, DataTable } from "@/components/DataTable";
import { DecisionButtons } from "@/components/DecisionButtons";
import { PageHeader } from "@/components/PageHeader";
import { RegistrationPlate } from "@/components/RegistrationPlate";
import { RequireRole } from "@/components/RequireRole";
import { label } from "@/lib/format";
import type { Vehicle } from "@/lib/types";
import { useApi } from "@/lib/useApi";

function PendingVehicles() {
  const { data, reload } = useApi<Vehicle[]>("/vehicles/pending");
  const columns: Column<Vehicle>[] = [
    {
      header: "Registration",
      cell: (vehicle) => <RegistrationPlate number={vehicle.registrationNumber} />,
    },
    { header: "Owner", cell: (vehicle) => vehicle.ownerName },
    { header: "Category", cell: (vehicle) => label(vehicle.category) },
    { header: "Chassis", cell: (vehicle) => vehicle.chassisNumber },
    { header: "Engine", cell: (vehicle) => vehicle.engineNumber },
    {
      header: "Decision",
      cell: (vehicle) => <DecisionButtons path={`/vehicles/${vehicle.id}`} onDone={reload} />,
    },
  ];

  return (
    <Stack gap="lg">
      <PageHeader
        title="Pending vehicles"
        description="Approving a vehicle issues its plate and tag ID."
      />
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
