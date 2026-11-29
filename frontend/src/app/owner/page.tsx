"use client";

import { Code, Stack, Title } from "@mantine/core";

import { type Column, DataTable } from "@/components/DataTable";
import { RequireRole } from "@/components/RequireRole";
import { StatusBadge } from "@/components/StatusBadge";
import type { Vehicle } from "@/lib/types";
import { useApi } from "@/lib/useApi";

import { RegisterVehicleForm } from "./RegisterVehicleForm";

const columns: Column<Vehicle>[] = [
  { header: "Registration", cell: (vehicle) => vehicle.registrationNumber },
  { header: "Category", cell: (vehicle) => vehicle.category },
  { header: "Chassis", cell: (vehicle) => vehicle.chassisNumber },
  { header: "Engine", cell: (vehicle) => vehicle.engineNumber },
  { header: "Status", cell: (vehicle) => <StatusBadge status={vehicle.status} /> },
  { header: "Tag ID", cell: (vehicle) => (vehicle.tagId ? <Code>{vehicle.tagId}</Code> : "-") },
  {
    header: "Plate",
    cell: (vehicle) => (vehicle.plateState ? <StatusBadge status={vehicle.plateState} /> : "-"),
  },
];

function MyVehicles() {
  const { data, reload } = useApi<Vehicle[]>("/vehicles/mine");

  return (
    <Stack>
      <Title order={2}>My vehicles</Title>
      <RegisterVehicleForm onSaved={reload} />
      <DataTable rows={data} columns={columns} empty="You have no vehicles yet." />
    </Stack>
  );
}

export default function OwnerPage() {
  return (
    <RequireRole role="OWNER">
      <MyVehicles />
    </RequireRole>
  );
}
