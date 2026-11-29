"use client";

import { Center, Loader, SimpleGrid, Stack, Title } from "@mantine/core";
import { IconCar } from "@tabler/icons-react";

import { EmptyState } from "@/components/EmptyState";
import { PageHeader } from "@/components/PageHeader";
import { RequireRole } from "@/components/RequireRole";
import type { Vehicle } from "@/lib/types";
import { useApi } from "@/lib/useApi";

import { RegisterVehicleForm } from "./RegisterVehicleForm";
import { VehicleCard } from "./VehicleCard";

function VehicleList({ vehicles }: { vehicles: Vehicle[] | undefined }) {
  if (!vehicles) {
    return (
      <Center py="xl">
        <Loader />
      </Center>
    );
  }
  if (vehicles.length === 0) {
    return (
      <EmptyState icon={<IconCar />} message="No vehicles yet. Register your first one above." />
    );
  }
  return (
    <SimpleGrid cols={{ base: 1, md: 2 }}>
      {vehicles.map((vehicle) => (
        <VehicleCard key={vehicle.id} vehicle={vehicle} />
      ))}
    </SimpleGrid>
  );
}

function MyVehicles() {
  const { data, reload } = useApi<Vehicle[]>("/vehicles/mine");

  return (
    <Stack gap="lg">
      <PageHeader
        title="My vehicles"
        description="Register a vehicle. After an officer approves it, you get its plate and tag ID."
      />
      <RegisterVehicleForm onSaved={reload} />
      <Title order={3}>Registered vehicles</Title>
      <VehicleList vehicles={data} />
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
