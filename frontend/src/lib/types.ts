export type VehicleCategory = "CAR" | "TRUCK" | "BUS";

export type Wallet = { balance: number };

export type Toll = {
  id: number;
  time: string;
  registrationNumber: string;
  category: VehicleCategory;
  amount: number;
  status: "PAID" | "UNPAID";
};

export type Vehicle = {
  id: number;
  chassisNumber: string;
  engineNumber: string;
  registrationNumber: string;
  category: VehicleCategory;
  status: "PENDING" | "APPROVED" | "REJECTED";
  ownerName: string;
  tagId: string | null;
};
