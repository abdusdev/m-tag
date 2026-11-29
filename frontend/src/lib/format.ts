export function money(amount: number) {
  return `Rs ${amount.toLocaleString("en-PK", { maximumFractionDigits: 2 })}`;
}

/** Turns a backend value such as TRANSFER_PENDING into "Transfer pending". */
export function label(value: string) {
  const words = value.replaceAll("_", " ").toLowerCase();
  return words.charAt(0).toUpperCase() + words.slice(1);
}
