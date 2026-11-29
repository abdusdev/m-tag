import { Card, Stack, Text, ThemeIcon } from "@mantine/core";

/** Says what will appear here, and what to do to make it appear. */
export function EmptyState({ icon, message }: { icon: React.ReactNode; message: string }) {
  return (
    <Card>
      <Stack align="center" py="lg" gap="sm">
        <ThemeIcon variant="light" size={56} radius="xl">
          {icon}
        </ThemeIcon>
        <Text c="dimmed" ta="center">
          {message}
        </Text>
      </Stack>
    </Card>
  );
}
