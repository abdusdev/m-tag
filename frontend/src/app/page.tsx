"use client";

import { Button, Card, Group, SimpleGrid, Stack, Text, ThemeIcon, Title } from "@mantine/core";
import { IconCar, IconNfc, IconUser, IconWallet } from "@tabler/icons-react";
import Link from "next/link";

import { RegistrationPlate } from "@/components/RegistrationPlate";
import { homeFor, useSession } from "@/lib/session";

import classes from "./page.module.css";

// The chain the whole system is built on, in lookup order.
const chain = [
  { icon: IconNfc, title: "Tag", text: "The plate holds only a tag ID." },
  { icon: IconCar, title: "Vehicle", text: "The tag leads to one approved vehicle." },
  { icon: IconUser, title: "Owner", text: "A sale moves the vehicle to the buyer." },
  { icon: IconWallet, title: "Wallet", text: "Tolls are charged to the owner's wallet." },
];

export default function HomePage() {
  const session = useSession();

  return (
    <Stack gap="lg">
      <Card className={classes.hero} padding="xl">
        <Group justify="space-between" gap="xl">
          <Stack maw={520}>
            <Title order={1}>
              {session ? `Welcome, ${session.name}` : "One plate for your car, tag and tolls"}
            </Title>
            <Text className={classes.heroText}>
              Register a vehicle, transfer it safely when you sell it, and pay tolls from your
              wallet.
            </Text>
            {session && (
              <Button component={Link} href={homeFor(session.role)} w="fit-content" size="md">
                Go to my area
              </Button>
            )}
            {session === null && (
              <Group>
                <Button component={Link} href="/signup" size="md">
                  Create an account
                </Button>
                <Button component={Link} href="/login" size="md" variant="white">
                  Log in
                </Button>
              </Group>
            )}
          </Stack>
          <RegistrationPlate number="LEA-1234" size="lg" />
        </Group>
      </Card>

      <Title order={3}>How a plate is linked</Title>
      <SimpleGrid cols={{ base: 1, xs: 2, md: 4 }}>
        {chain.map((step) => (
          <Card key={step.title}>
            <ThemeIcon variant="light" size={44} radius="md" mb="sm">
              <step.icon size={24} />
            </ThemeIcon>
            <Text fw={800}>{step.title}</Text>
            <Text size="sm" c="dimmed">
              {step.text}
            </Text>
          </Card>
        ))}
      </SimpleGrid>
    </Stack>
  );
}
