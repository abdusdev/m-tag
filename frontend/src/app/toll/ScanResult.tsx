import { Alert, Card, Group, Stack, Text, Title } from "@mantine/core";
import { IconAlertTriangle, IconCircleCheck } from "@tabler/icons-react";

import { RegistrationPlate } from "@/components/RegistrationPlate";
import { StatusBadge } from "@/components/StatusBadge";
import { label, money } from "@/lib/format";
import type { Toll } from "@/lib/types";

export function ScanResult({ toll }: { toll: Toll }) {
  const paid = toll.status === "PAID";
  return (
    <Card>
      <Stack>
        <Group justify="space-between">
          <RegistrationPlate number={toll.registrationNumber} size="md" />
          <StatusBadge status={toll.status} />
        </Group>
        <div>
          <Title order={1} fz={44}>
            {money(toll.amount)}
          </Title>
          <Text c="dimmed">
            {label(toll.category)} toll at {toll.plazaName}
          </Text>
        </div>
        <Alert
          color={paid ? "motorway" : "yellow"}
          icon={paid ? <IconCircleCheck /> : <IconAlertTriangle />}
          title="The car may pass"
        >
          {paid
            ? "Paid from the owner's wallet."
            : "The balance is too low, so the toll is recorded as unpaid."}
        </Alert>
      </Stack>
    </Card>
  );
}
