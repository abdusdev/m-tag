"use client";

import { Button } from "@mantine/core";
import { useState } from "react";

import { postJson } from "@/lib/api";
import { showError, showSuccess } from "@/lib/notify";
import type { Transfer } from "@/lib/types";

export function AcceptButton({ transferId, onDone }: { transferId: number; onDone: () => void }) {
  const [busy, setBusy] = useState(false);

  async function accept() {
    setBusy(true);
    try {
      const result = await postJson<Transfer>(`/transfers/${transferId}/accept`);
      if (result.status === "ACCEPTED") {
        showSuccess("Accepted. An officer must now approve it.");
      } else {
        showError(
          new Error(
            "Rejected: the identity check or the tax, challan and bank NOC check did not pass.",
          ),
        );
      }
    } catch (error) {
      showError(error);
    } finally {
      setBusy(false);
      onDone();
    }
  }

  return (
    <Button size="xs" loading={busy} onClick={accept}>
      Accept
    </Button>
  );
}
