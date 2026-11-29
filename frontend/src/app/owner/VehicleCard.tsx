import { ActionIcon, Card, CopyButton, Divider, Group, Stack, Text, Tooltip } from "@mantine/core";
import { IconCheck, IconCopy } from "@tabler/icons-react";

import { RegistrationPlate } from "@/components/RegistrationPlate";
import { StatusBadge } from "@/components/StatusBadge";
import { label } from "@/lib/format";
import type { Vehicle } from "@/lib/types";

function Detail({ name, children }: { name: string; children: React.ReactNode }) {
  return (
    <Group justify="space-between" wrap="nowrap">
      <Text size="sm" c="dimmed">
        {name}
      </Text>
      <Text size="sm" fw={600} component="div">
        {children}
      </Text>
    </Group>
  );
}

function TagId({ tagId }: { tagId: string }) {
  return (
    <Group gap={6} wrap="nowrap">
      {tagId}
      <CopyButton value={tagId}>
        {({ copied, copy }) => (
          <Tooltip label={copied ? "Copied" : "Copy tag ID"}>
            <ActionIcon variant="subtle" onClick={copy} aria-label="Copy tag ID">
              {copied ? <IconCheck size={16} /> : <IconCopy size={16} />}
            </ActionIcon>
          </Tooltip>
        )}
      </CopyButton>
    </Group>
  );
}

export function VehicleCard({ vehicle }: { vehicle: Vehicle }) {
  return (
    <Card>
      <Stack gap="sm">
        <Group justify="space-between">
          <RegistrationPlate number={vehicle.registrationNumber} size="md" />
          <StatusBadge status={vehicle.status} />
        </Group>
        <Divider />
        <Detail name="Category">{label(vehicle.category)}</Detail>
        <Detail name="Chassis number">{vehicle.chassisNumber}</Detail>
        <Detail name="Engine number">{vehicle.engineNumber}</Detail>
        <Detail name="Tag ID">
          {vehicle.tagId ? <TagId tagId={vehicle.tagId} /> : "Issued after approval"}
        </Detail>
        {vehicle.plateState && (
          <Detail name="Plate">
            <StatusBadge status={vehicle.plateState} />
          </Detail>
        )}
      </Stack>
    </Card>
  );
}
