import { Card, Stack, Text, Title } from "@mantine/core";

export default function HomePage() {
  return (
    <Stack>
      <Title order={2}>Welcome</Title>
      <Card withBorder>
        <Text>Vehicle registration, ownership transfer, wallet and toll in one place.</Text>
      </Card>
    </Stack>
  );
}
