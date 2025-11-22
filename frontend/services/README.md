# API Services Documentation

## Overview

This directory contains all API service modules for the OEM EV Warranty System. Each service is a singleton class that handles specific domain logic and API calls.

## Structure

```
services/
├── index.ts           # Central export point
├── authService.ts     # Authentication & authorization
├── vehicleService.ts  # Vehicle management
└── claimService.ts    # Warranty claim management
```

## Configuration

### 1. Environment Variables

Copy `.env.local.example` to `.env.local` and configure:

```bash
NEXT_PUBLIC_API_URL=http://localhost:8080/api
```

### 2. API Client Features

- **Automatic Token Injection**: JWT token from localStorage is automatically attached to all requests
- **401 Auto-Logout**: Automatically logs out user when token expires
- **Request/Response Logging**: Detailed logging in development mode
- **Error Handling**: Standardized error handling for common HTTP status codes
- **Timeout**: 30-second default timeout for all requests

## Usage Examples

### Authentication Service

```typescript
import { authService } from '@/services';

// Login
const loginUser = async () => {
  try {
    const response = await authService.login({
      username: 'admin',
      password: 'password123'
    });
    console.log('Logged in:', response.user);
  } catch (error) {
    console.error('Login failed:', error);
  }
};

// Check authentication
if (authService.isAuthenticated()) {
  const user = authService.getCurrentUser();
  console.log('Current user:', user);
}

// Check roles
if (authService.hasRole('ROLE_ADMIN')) {
  console.log('User is admin');
}

// Logout
authService.logout();
```

### Vehicle Service

```typescript
import { vehicleService } from '@/services';

// Get all vehicles
const fetchVehicles = async () => {
  try {
    const vehicles = await vehicleService.getAllVehicles();
    console.log('Vehicles:', vehicles);
  } catch (error) {
    console.error('Failed to fetch vehicles:', error);
  }
};

// Get vehicle by VIN
const checkVIN = async (vin: string) => {
  try {
    const vehicle = await vehicleService.getVehicleByVIN(vin);
    console.log('Vehicle found:', vehicle);
  } catch (error) {
    console.error('VIN not found:', error);
  }
};

// Create new vehicle
const addVehicle = async () => {
  try {
    const newVehicle = await vehicleService.createVehicle({
      vin: '1HGBH41JXMN109186',
      licensePlate: '30A-12345',
      ownerName: 'Nguyen Van A',
      currentMileage: 5000,
      purchaseDate: '2024-01-15'
    });
    console.log('Vehicle created:', newVehicle);
  } catch (error) {
    console.error('Failed to create vehicle:', error);
  }
};

// Validate VIN format
if (vehicleService.validateVIN('1HGBH41JXMN109186')) {
  console.log('VIN is valid');
}
```

### Claim Service

```typescript
import { claimService, ClaimStatus } from '@/services';

// Get all claims
const fetchClaims = async () => {
  try {
    const claims = await claimService.getAllClaims();
    console.log('Claims:', claims);
  } catch (error) {
    console.error('Failed to fetch claims:', error);
  }
};

// Create new claim
const createClaim = async () => {
  const claimData = {
    vin: '1HGBH41JXMN109186',
    mileageAtIncident: 5500,
    description: 'Engine failure - requires immediate repair',
    parts: [
      {
        partCode: 'ENG-001',
        partName: 'Electric Motor',
        quantity: 1,
        unitPrice: 50000000
      },
      {
        partCode: 'BAT-002',
        partName: 'Battery Module',
        quantity: 2,
        unitPrice: 30000000
      }
    ]
  };

  // Validate before submitting
  const validation = claimService.validateClaimData(claimData);
  if (!validation.isValid) {
    console.error('Validation errors:', validation.errors);
    return;
  }

  try {
    const newClaim = await claimService.createClaim(claimData);
    console.log('Claim created:', newClaim);
  } catch (error) {
    console.error('Failed to create claim:', error);
  }
};

// Update claim status
const approveClaim = async (claimId: number) => {
  try {
    await claimService.approveClaim(claimId, 'Approved by admin');
    console.log('Claim approved');
  } catch (error) {
    console.error('Failed to approve claim:', error);
  }
};

// Get claims by status
const getPendingClaims = async () => {
  try {
    const claims = await claimService.getClaimsByStatus(ClaimStatus.PENDING);
    console.log('Pending claims:', claims);
  } catch (error) {
    console.error('Failed to fetch claims:', error);
  }
};

// Search claims
const searchClaims = async () => {
  try {
    const results = await claimService.searchClaims({
      status: ClaimStatus.APPROVED,
      fromDate: '2024-01-01',
      toDate: '2024-12-31',
      minAmount: 10000000
    });
    console.log('Search results:', results);
  } catch (error) {
    console.error('Search failed:', error);
  }
};
```

## Using in React Components

### Example: Vehicle List Component

```typescript
'use client';

import { useState, useEffect } from 'react';
import { vehicleService, Vehicle } from '@/services';
import { AxiosError } from 'axios';

export default function VehicleList() {
  const [vehicles, setVehicles] = useState<Vehicle[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    loadVehicles();
  }, []);

  const loadVehicles = async () => {
    try {
      setLoading(true);
      const data = await vehicleService.getAllVehicles();
      setVehicles(data);
      setError(null);
    } catch (err) {
      if (err instanceof AxiosError) {
        setError(err.response?.data?.message || err.message);
      } else {
        setError('Failed to load vehicles');
      }
    } finally {
      setLoading(false);
    }
  };

  if (loading) return <div>Loading...</div>;
  if (error) return <div>Error: {error}</div>;

  return (
    <div>
      {vehicles.map(vehicle => (
        <div key={vehicle.id}>{vehicle.vin}</div>
      ))}
    </div>
  );
}
```

## Error Handling

All services throw errors that can be caught and handled:

```typescript
import { AxiosError } from 'axios';

try {
  await vehicleService.createVehicle(vehicleData);
} catch (error) {
  if (error instanceof AxiosError) {
    // HTTP error
    console.error('Status:', error.response?.status);
    console.error('Message:', error.response?.data?.message);
    
    if (error.response?.status === 409) {
      console.error('Vehicle already exists');
    }
  } else {
    // Other error
    console.error('Unexpected error:', error);
  }
}
```

## Best Practices

1. **Always handle errors**: Wrap service calls in try-catch blocks
2. **Use TypeScript types**: Leverage type safety provided by services
3. **Validate before submit**: Use built-in validation methods
4. **Check authentication**: Use `authService.isAuthenticated()` before protected actions
5. **Handle loading states**: Show loading indicators during async operations
6. **Provide user feedback**: Display success/error messages after operations

## API Client Configuration

The API client (`lib/apiClient.ts`) is pre-configured with:

- Base URL from environment variables
- Automatic JWT token injection
- Response/Request interceptors
- Error handling and logging
- 30-second timeout

You can import and use it directly for custom API calls:

```typescript
import apiClient from '@/lib/apiClient';

// Custom API call
const response = await apiClient.get('/custom-endpoint');
```

## Security Notes

- JWT tokens are stored in `localStorage`
- Tokens are automatically attached to all requests via interceptors
- 401 responses trigger automatic logout
- Never expose sensitive data in error messages
- Always validate user input before sending to API

## Development Tips

- Check browser console for detailed API logs in development mode
- Use React DevTools to inspect component state
- Test error scenarios by modifying API responses
- Use Postman/Thunder Client to test backend APIs independently

## Support

For issues or questions, please contact the development team.
