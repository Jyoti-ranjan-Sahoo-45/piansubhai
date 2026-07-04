export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

export interface AuthResponse {
  token: string;
  email: string;
  role: 'USER' | 'VENDOR' | 'ADMIN';
  name: string;
}

export interface UserProfileResponse {
  id: number;
  name: string;
  mobile: string;
  email: string;
  company: string;
  state: string;
  district: string;
  city: string;
  pincode: string;
  createdAt: string;
  active: boolean;
}

export interface VendorProfileResponse {
  id: number;
  name: string;
  contact: string;
  company: string;
  email: string;
  state: string;
  district: string;
  city: string;
  pincode: string;
  subscriptionStatus: 'PENDING' | 'ACTIVE' | 'EXPIRED';
  subscriptionExpiry: string | null;
  rating: number;
  completedPickups: number;
  avgResponseTime: number;
  serviceArea?: string;
  preferredCategories: string[];
  createdAt: string;
  active: boolean;
}

export interface PickupRequestResponse {
  id: number;
  requestId: string;
  userName: string;
  vendorName: string;
  category: string;
  customCategory: string;
  subCategory: string;
  quantity: number;
  unit: string;
  pickupLocation: string;
  pickupDate: string;
  pickupTime: string;
  status: string;
  vendorCost: number;
  platformFee: number;
  totalAmount: number;
  paymentStatus: 'PENDING' | 'PAID' | 'REFUNDED';
  disposalMethod: string;
  disposalFacility: string;
  disposalDate: string;
  hazardous: boolean;
  contactPerson: string;
  alternateContact: string;
  specialInstructions: string;
  remarks: string;
  wasteImages: string[];
  disposalEvidencePath?: string;
  paymentScreenshotPath?: string;
  transactionRef?: string;
  createdAt: string;
  updatedAt: string;
}

export interface UserKpiResponse {
  totalRequests: number;
  activeRequests: number;
  completedRequests: number;
  totalQuantityDisposed: number;
  totalAmountSpent: number;
  pendingPaymentRequests: number;
  pendingQuotes: number;
  avgTurnaroundHours: number;
}

export interface ChartDataPoint {
  label: string;
  value: number;
}

export interface UserAnalyticsResponse {
  wasteByCategory: Record<string, number>;
  monthlyTrend: ChartDataPoint[];
  spendTrend: ChartDataPoint[];
  statusDistribution: Record<string, number>;
  vendorUsage: Record<string, number>;
}

export interface VendorKpiResponse {
  totalRequestsReceived: number;
  pendingRequests: number;
  pendingPaymentRequests: number;
  inProgressRequests: number;
  completedRequests: number;
  totalEarnings: number;
  totalQuantityCollected: number;
  acceptanceRate: number;
  avgResponseTimeHours: number;
}

export interface VendorAnalyticsResponse {
  earningsTrend: ChartDataPoint[];
  requestsByCategory: Record<string, number>;
  requestsByGeography: Record<string, number>;
  acceptanceVsRejection: ChartDataPoint[];
  cycleTime: ChartDataPoint[];
  quantityByCategory: Record<string, number>;
}

export interface NotificationResponse {
  id: number;
  title: string;
  message: string;
  type: string;
  isRead: boolean;
  createdAt: string;
}

export interface State {
  id: number;
  name: string;
}

export interface District {
  id: number;
  name: string;
  stateId: number;
}

export interface City {
  id: number;
  name: string;
  districtId: number;
}

export interface WasteCategory {
  id: number;
  name: string;
  description: string;
}

export interface VendorSelectResponse {
  id: number;
  name: string;
  district?: string;
  city?: string;
  rating: number;
  completedPickups: number;
  avgResponseTime: number;
  serviceArea?: string;
  preferredCategories: string[];
}

export interface PagedResponse<T> {
  content: T[];
  pageable: any;
  totalElements: number;
  totalPages: number;
  last: boolean;
  size: number;
  number: number;
  sort: any;
  numberOfElements: number;
  first: boolean;
  empty: boolean;
}
