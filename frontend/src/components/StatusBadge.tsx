import { Badge } from "@mantine/core";

const colors: Record<string, string> = {
  PENDING: "yellow",
  ACCEPTED: "blue",
  ACTIVE: "teal",
  TRANSFER_PENDING: "blue",
  APPROVED: "teal",
  PAID: "teal",
  REJECTED: "red",
  UNPAID: "red",
};

export function StatusBadge({ status }: { status: string }) {
  return <Badge color={colors[status] ?? "gray"}>{status}</Badge>;
}
