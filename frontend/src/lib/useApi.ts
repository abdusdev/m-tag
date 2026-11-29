import { useCallback, useEffect, useState } from "react";

import { api } from "@/lib/api";
import { showError } from "@/lib/notify";

/** Loads data from the backend. Call `reload` after changing it. */
export function useApi<T>(path: string) {
  const [data, setData] = useState<T>();
  const [version, setVersion] = useState(0);

  useEffect(() => {
    let active = true;
    api<T>(path)
      .then((result) => active && setData(result))
      .catch((error) => active && showError(error));
    return () => {
      active = false;
    };
  }, [path, version]);

  const reload = useCallback(() => setVersion((current) => current + 1), []);
  return { data, reload };
}
