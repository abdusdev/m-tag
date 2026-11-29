export function money(amount: number) {
  return `Rs ${amount.toLocaleString("en-PK", { maximumFractionDigits: 2 })}`;
}
