import { Card, Center, Loader, Table } from "@mantine/core";
import { IconInbox } from "@tabler/icons-react";

import { EmptyState } from "./EmptyState";

export type Column<T> = { header: string; cell: (row: T) => React.ReactNode };

/** The one table style used by every list. Shows a loader until the rows arrive. */
export function DataTable<T extends { id: number }>({
  rows,
  columns,
  empty,
}: {
  rows: T[] | undefined;
  columns: Column<T>[];
  empty: string;
}) {
  if (!rows) {
    return (
      <Center py="xl">
        <Loader />
      </Center>
    );
  }
  if (rows.length === 0) {
    return <EmptyState icon={<IconInbox />} message={empty} />;
  }
  return (
    <Card padding={0}>
      <Table.ScrollContainer minWidth={600}>
        <Table verticalSpacing="md" horizontalSpacing="lg" highlightOnHover>
          <Table.Thead bg="gray.0">
            <Table.Tr>
              {columns.map((column) => (
                <Table.Th key={column.header} c="dimmed">
                  {column.header}
                </Table.Th>
              ))}
            </Table.Tr>
          </Table.Thead>
          <Table.Tbody>
            {rows.map((row) => (
              <Table.Tr key={row.id}>
                {columns.map((column) => (
                  <Table.Td key={column.header}>{column.cell(row)}</Table.Td>
                ))}
              </Table.Tr>
            ))}
          </Table.Tbody>
        </Table>
      </Table.ScrollContainer>
    </Card>
  );
}
