import { Center, Loader, Table, Text } from "@mantine/core";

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
      <Center>
        <Loader />
      </Center>
    );
  }
  if (rows.length === 0) {
    return <Text c="dimmed">{empty}</Text>;
  }
  return (
    <Table.ScrollContainer minWidth={600}>
      <Table striped withTableBorder>
        <Table.Thead>
          <Table.Tr>
            {columns.map((column) => (
              <Table.Th key={column.header}>{column.header}</Table.Th>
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
  );
}
