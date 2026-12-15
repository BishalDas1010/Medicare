# Implementation Plan: Family Care & Family Invitation System in Madicare

This implementation plan outlines the architecture, database schema, Firestore collections, Cloud Functions, and Compose UI screens for the **Family Care & Family Invitation System** in Madicare.

## Architecture & Project Inspection Summary

- **Local Persistence**: Room Database (`AppDatabase`, version 5) with AES-256-GCM local encryption (`EncryptionManager`).
- **Authentication**: Firebase Authentication (Google and Passwordless Email Magic Link).
- **Architecture**: MVVM + Clean Architecture, Hilt Dependency Injection, StateFlow, Kotlin Coroutines.
- **Medicine Management**: `medicine_details` table associated with `userId` / `profileId`.

---

## Proposed Cloud Database Schema (Firestore)

```
families/{familyId}
  familyName: String
  ownerUid: String
  createdAt: Long

families/{familyId}/profiles/{profileId}
  name: String
  relationship: String
  dateOfBirth: String
  gender: String
  bloodGroup: String
  profileType: String ("DEPENDENT" or "INDEPENDENT")
  linkedUid: String?
  createdBy: String
  createdAt: Long

families/{familyId}/profiles/{profileId}/access/{uid}
  role: String ("OWNER" | "EDITOR" | "VIEWER")
  canViewMedicines: Boolean
  canManageMedicines: Boolean
  canViewReports: Boolean
  canEditProfile: Boolean
  status: String ("ACTIVE" | "PENDING" | "REVOKED")

families/{familyId}/profiles/{profileId}/medicines/{medicineId}
  // Medicine properties mirroring local schema

families/{familyId}/invitations/{invitationId}
  profileId: String
  invitedBy: String
  invitedEmail: String
  invitedPhone: String
  status: String ("PENDING" | "ACCEPTED" | "DECLINED" | "EXPIRED")
  tokenHash: String
  expiresAt: Long
  createdAt: Long

users/{uid}/familyLinks/{linkId}
  familyId: String
  profileId: String
  role: String
```

---

## Local Room Database Modifications

1. **`ProfileEntity`**:
   - Add `profileType: String = "DEPENDENT"` ("DEPENDENT" vs "INDEPENDENT").
   - Add `linkedUid: String? = null`.
   - Add `familyId: String = ""`.

2. **`medicine_details`**:
   - Ensure `profileId: Long` or `userId: Long` maps cleanly to the selected family member profile so medicines are filtered per family member.

---

## Proposed Changes & New Files

### 1. Data & Domain Layer
- **[NEW]** `data/model/FamilyProfileEntity.kt` / Room entity updates.
- **[NEW]** `data/remote/FamilyFirestoreDataSource.kt`
- **[NEW]** `data/repository/FamilyRepositoryImpl.kt`
- **[NEW]** `domain/repository/FamilyRepository.kt`
- **[NEW]** `domain/usecase/ManageFamilyProfilesUseCase.kt`
- **[NEW]** `domain/usecase/ManageInvitationsUseCase.kt`

### 2. Presentation & UI Layer (`ui/family/`)
- **[NEW]** `FamilyCareScreen.kt` - Family member profile cards, medicine count, profile type badge, Add/Invite buttons.
- **[NEW]** `AddFamilyMemberScreen.kt` - Dependent profile form (Name, Relationship, DOB, Gender, Blood Group, Photo).
- **[NEW]** `InviteFamilyMemberScreen.kt` - Invite adult independent member by email/phone with permissions.
- **[NEW]** `FamilyMemberProfileScreen.kt` - Detailed view of member info and their medicines.
- **[NEW]** `PendingInvitationsScreen.kt` - List of pending family invitations to accept or decline.
- **[NEW]** `FamilyCareViewModel.kt` - StateFlow ViewModel coordinating family members, permissions, and invitations.

### 3. Backend (Firebase Cloud Functions - TypeScript)
- `createFamily`
- `createDependent`
- `createFamilyInvitation`
- `acceptFamilyInvitation`
- `declineFamilyInvitation`
- `revokeFamilyInvitation`
- `removeFamilyMember`
- `updateFamilyPermissions`

---

## Verification Plan

### Automated Tests
- Unit tests for `FamilyCareViewModel`, invitation validation, and permission checks.

### Manual Verification
- Deploy to device/emulator.
- Add dependent family member (e.g. Child / Elderly Parent).
- Add medicine specifically assigned to dependent profile.
- Send family invitation to an independent member.
- Accept/decline invitation flow.
- Verify offline accessibility of local family profiles and medicines.
