import { Anchor, Card, Center, Stack, Text, Title } from "@mantine/core";
import Link from "next/link";

/** The shared frame of the login and sign-up pages, with a link to the other one. */
export function AuthCard({
  title,
  subtitle,
  question,
  link,
  children,
}: {
  title: string;
  subtitle: string;
  question: string;
  link: { href: string; label: string };
  children: React.ReactNode;
}) {
  return (
    <Center mt="xl">
      <Card withBorder w={400} maw="100%" padding="lg">
        <Stack>
          <div>
            <Title order={2}>{title}</Title>
            <Text size="sm" c="dimmed">
              {subtitle}
            </Text>
          </div>
          {children}
          <Text size="sm" ta="center">
            {question}{" "}
            <Anchor component={Link} href={link.href}>
              {link.label}
            </Anchor>
          </Text>
        </Stack>
      </Card>
    </Center>
  );
}
