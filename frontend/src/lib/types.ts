export type VehicleCategory = "CAR" | "TRUCK" | "BUS";

export type Wallet = { walletId: number; balance: number };

export type TollPlaza = { id: number; name: string; location: string };

export type Toll = {
  id: number;
  time: string;
  registrationNumber: string;
  plazaName: string;
  category: VehicleCategory;
  amount: number;
  status: "PAID" | "UNPAID";
};

export type Transfer = {
  id: number;
  status: "PENDING" | "ACCEPTED" | "APPROVED" | "REJECTED";
  registrationNumber: string;
  sellerName: string;
  sellerCnic: string;
  buyerName: string;
  buyerCnic: string;
  approvedByName: string | null;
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
  plateState: string | null;
};
