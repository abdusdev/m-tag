import { Text, Title } from "@mantine/core";

export function PageHeader({ title, description }: { title: string; description: string }) {
  return (
    <div>
      <Title order={2}>{title}</Title>
      <Text c="dimmed" maw={620}>
        {description}
      </Text>
    </div>
  );
}
