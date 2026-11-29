import { Anchor, Card, Center, SimpleGrid, Stack, Text, Title } from "@mantine/core";
import Link from "next/link";

import classes from "./AuthCard.module.css";
import { RegistrationPlate } from "./RegistrationPlate";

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
    <Center mt={{ base: 0, md: "xl" }}>
      <Card padding={0} w="100%" maw={880} shadow="sm">
        <SimpleGrid cols={{ base: 1, sm: 2 }} spacing={0}>
          <Stack
            className={classes.aside}
            p="xl"
            justify="center"
            align="flex-start"
            visibleFrom="sm"
          >
            <RegistrationPlate number="AIO-001" size="md" />
            <Title order={3}>Your car, tag and wallet in one place</Title>
            <Text className={classes.asideText}>
              The number plate carries only a tag ID. Everything else stays safely linked in the
              system.
            </Text>
          </Stack>
          <Stack p="xl">
            <div>
              <Title order={2}>{title}</Title>
              <Text size="sm" c="dimmed">
                {subtitle}
              </Text>
            </div>
            {children}
            <Text size="sm" ta="center">
              {question}{" "}
              <Anchor component={Link} href={link.href} fw={700}>
                {link.label}
              </Anchor>
            </Text>
          </Stack>
        </SimpleGrid>
      </Card>
    </Center>
  );
}
