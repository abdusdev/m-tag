import { Badge } from "@mantine/core";

import { label } from "@/lib/format";

const colors: Record<string, string> = {
  PENDING: "yellow",
  ACCEPTED: "blue",
  ACTIVE: "motorway",
  TRANSFER_PENDING: "blue",
  APPROVED: "motorway",
  PAID: "motorway",
  REJECTED: "red",
  UNPAID: "red",
};

export function StatusBadge({ status }: { status: string }) {
  return <Badge color={colors[status] ?? "gray"}>{label(status)}</Badge>;
}
