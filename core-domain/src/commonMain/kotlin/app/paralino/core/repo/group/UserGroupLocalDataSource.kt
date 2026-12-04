package app.paralino.core.repo.group

import app.paralino.core.db.AppPrefs
import app.paralino.core.db.MainDatabaseHelper
import app.paralino.core.domain.crypto.group.VerificationResult
import app.paralino.core.models.Resource
import app.paralino.core.models.base.asGroupOrSpaceId
import app.paralino.core.models.data
import app.paralino.core.models.group.UserGroup
import app.paralino.core.models.group.UserGroupWithMembers
import app.paralino.core.models.group.UserGroupWithMetadata
import app.paralino.core.models.location.MemberModel
import app.paralino.core.models.location.MemberModelWithLocations
import app.paralino.core.models.location.MemberModelWithLocationsAndGroup
import app.paralino.core.models.mappers.GroupPlaceMapperLocal
import app.paralino.core.models.mappers.GroupPrivacyZoneMapperLocal
import app.paralino.core.models.mappers.GroupsMapperLocal
import app.paralino.core.models.mappers.MemberWithLocationsMapperLocal
import app.paralino.core.models.raw.GroupDocumentRaw
import app.paralino.core.models.raw.GroupPlaceWithSettingsRaw
import app.paralino.core.models.raw.GroupPrivacyZoneRaw
import app.paralino.core.models.raw.GroupWithMembersAndPlacesRaw
import app.paralino.core.models.raw.MemberWithLocationsRaw
import app.paralino.core.provider.ICoroutineScopeProvider
import app.paralino.core.repo.location.LocationLocalDataSource
import app.paralino.core.repo.places.PlaceActivityDataSource
import app.paralino.core.utils.extensions.combine
import app.paralino.core.utils.extensions.distinctFlowOfList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class UserGroupLocalDataSource constructor(
    private val database: MainDatabaseHelper,
    private val mapper: GroupsMapperLocal,
    private val memberMapper: MemberWithLocationsMapperLocal,
    private val placeMapper: GroupPlaceMapperLocal,
    private val privacyZoneMapper: GroupPrivacyZoneMapperLocal,
    private val memberLocal: LocationLocalDataSource,
    private val placeActivity: PlaceActivityDataSource,
    private val appPrefs: AppPrefs,
    private val scopeProvider: ICoroutineScopeProvider
) {

    val allGroupsState: StateFlow<Resource<List<UserGroupWithMetadata>>> =
        database.observe { getAllGroupsWithMetadata() }
            .map { Resource.Ready(it) }
            .conflate()
            .distinctUntilChanged { old, new ->
                old.data.sortedBy { it.id }.toTypedArray()
                    .contentDeepEquals(new.data.sortedBy { it.id }.toTypedArray())
            }
            .stateIn(
                scope = scopeProvider.defaultIOScope,
                started = SharingStarted.Eagerly,
                initialValue = Resource.NotInitialized
            )

    suspend fun recreateGroups(data: List<GroupWithMembersAndPlacesRaw>) {
        database.groupRelatedDao.recreateGroupsWithMembersAndPlaces(
            groups = data.map { mapper.remote2Local(it.group.group) },
            members = data.flatMap { it.group.members.map { memberMapper.remote2Local(it.member) } },
            locations = data.flatMap {
                it.group.members.flatMap { member ->
                    member.locations.map { memberMapper.remote2Local(member.member, it) }
                }
            },
            places = data.flatMap { it.places.map { placeMapper.remote2Local(it.place) } },
            placeSettings = data.flatMap { it.places.mapNotNull { it.settings?.let { placeMapper.remote2Local(it) } } },
            privacyZones = data.flatMap { it.privacyZones.map { privacyZoneMapper.remote2Local(it) } },
        )
        database.contactDao.recreateContacts(
            contacts = data.flatMap { it.group.members.mapNotNull { it.member.contactRaw } }
                .distinctBy { it.id }
                .map { memberMapper.remote2Local(it) }
        )
        placeActivity.recreatePlaces(places = data.flatMap { it.places })
    }

    suspend fun updateOrCreateGroupWithMembersAndPlaces(group: GroupWithMembersAndPlacesRaw) {
        database.groupRelatedDao.recreateGroupWithMembersAndPlaces(
            group = mapper.remote2Local(group.group.group),
            members = group.group.members.map { memberMapper.remote2Local(it.member) },
            locations = group.group.members.flatMap { member ->
                member.locations.map { memberMapper.remote2Local(member.member, it) }
            },
            places = group.places.map { placeMapper.remote2Local(it.place) },
            placeSettings = group.places.mapNotNull { it.settings?.let { placeMapper.remote2Local(it) } },
            privacyZones = group.privacyZones.map { privacyZoneMapper.remote2Local(it) },
        )
        database.contactDao.replaceContactsForUsers(
            contactUserIds = group.group.members.map { it.member.ownerUserId },
            contacts = group.group.members.mapNotNull { it.member.contactRaw?.let { memberMapper.remote2Local(it) } }
        )
        placeActivity.recreatePlacesForGroup(groupId = group.group.group.id.asGroupOrSpaceId(), places = group.places)
    }

    suspend fun updateOrCreateMember(member: MemberWithLocationsRaw) {
        database.groupRelatedDao.createOrUpdateMemberWithLocations(
            memberEntity = memberMapper.remote2Local(member.member),
            memberLocations = member.locations.map { memberMapper.remote2Local(member.member, it) }
        )
    }

    suspend fun updateGroupOnly(group: GroupDocumentRaw) {
        database.groupRelatedDao.createGroup(mapper.remote2Local(group))
    }

//    suspend fun recreatePlaces(places: List<GroupPlaceWithSettingsRaw>) {
//        database.groupRelatedDao.recreateAllPlacesWithSettings(
//            placeEntity = places.map { placeMapper.remote2Local(it.place) },
//            placeSettings = places.mapNotNull { it.settings?.let { placeMapper.remote2Local(it) } }
//        )
//    }

    suspend fun updateOrCreatePlace(place: GroupPlaceWithSettingsRaw) {
        database.groupRelatedDao.recreatePlaceWithSettings(
            placeEntity = placeMapper.remote2Local(place.place),
            placeSettings = place.settings?.let { placeMapper.remote2Local(it) }
        )
    }

    suspend fun recreatePlacesForGroup(
        groupId: String,
        places: List<GroupPlaceWithSettingsRaw>
    ) {
        database.groupRelatedDao.recreateAllPlacesWithSettings(
            groupId = groupId,
            placeEntity = places.map { placeMapper.remote2Local(it.place) },
            placeSettings = places.mapNotNull { it.settings?.let { placeMapper.remote2Local(it) } }
        )
        placeActivity.recreatePlacesForGroup(groupId = groupId.asGroupOrSpaceId(), places = places)
    }

    suspend fun updateOrCreatePrivacyZone(zone: GroupPrivacyZoneRaw) {
        database.groupRelatedDao.createPrivacyZone(privacyZoneMapper.remote2Local(zone))
    }

    suspend fun recreatePrivacyZonesForGroup(
        groupId: String,
        zones: List<GroupPrivacyZoneRaw>,
    ) {
        database.groupRelatedDao.recreatePrivacyZonesForGroup(
            groupId = groupId,
            zones = zones.map { privacyZoneMapper.remote2Local(it) },
        )
    }

    suspend fun deletePrivacyZone(zoneId: String) {
        database.groupRelatedDao.deletePrivacyZone(zoneId = zoneId)
    }

    // TODO if group is deleted, changes are not propagated because of filterNotNull()

    fun getGroupRawPresentation(groupId: String): Flow<Pair<GroupDocumentRaw, UserGroup>> {
        return database.groupRelatedDao.getGroup(groupId = groupId)
            .filterNotNull()
            .map { mapper.local2Remote(it) to mapper.local2Core(it) }
    }

    fun getGroupWithoutMembers(groupId: String): Flow<UserGroup> {
        return database.groupRelatedDao.getGroup(groupId = groupId)
            .filterNotNull()
            .map { mapper.local2Core(it) }
    }

    fun getGroupWithMetadata(groupId: String): Flow<UserGroupWithMetadata> {
        return combine(
            database.groupRelatedDao.getGroup(groupId = groupId)
                .filterNotNull(),
            database.groupRelatedDao.getMember(groupId = groupId, userId = appPrefs.userId)
                .filterNotNull(),
            memberLocal.getMemberCountInGroup(groupId)
                .distinctUntilChanged(),
            database.groupRelatedDao.getLocationCountForUsersInGroup(groupId = groupId)
                .filterNotNull()
                .distinctUntilChanged(),
            database.groupRelatedDao.getPlacesCountForGroup(groupId)
                .filterNotNull()
                .distinctUntilChanged(),
            database.groupRelatedDao.getPrivacyZonesCountForGroup(groupId, appPrefs.userId)
                .filterNotNull()
                .distinctUntilChanged(),
        ) { groupEntity, currentUserMember, memberCount, devicesPerMember, placesCount, privacyZonesCount ->
            val group = mapper.local2Core(groupEntity)
            UserGroupWithMetadata(
                group = group,
                memberCount = memberCount,
                placesCount = placesCount,
                privacyZonesCount = privacyZonesCount,
                devicesPerMember = devicesPerMember,
                verification = memberMapper.local2Core(
                    member = currentUserMember,
                    memberLocations = emptyList(),
                    memberRelatedContacts = emptyList(),
                    group = group
                ).member.verificationResult
            )
        }
    }

    fun getGroupWithMembers(groupId: String): Flow<UserGroupWithMembers?> {
        return combine(
            database.groupRelatedDao.getGroup(groupId = groupId).distinctUntilChanged(),
            database.groupRelatedDao.getAllMembersForGroup(groupId = groupId).distinctFlowOfList(),
            database.groupRelatedDao.getMemberLocationsForGroup(groupId = groupId).distinctFlowOfList(),
            database.contactDao.observeAll().distinctFlowOfList(),
        ) { groupEntity, members, locations, contacts ->
            if(groupEntity != null && members.isNotEmpty()) {
                // TODO double check this - sometimes it crashes on logout or expired session with NoSuchElement exception
                // mostly likely because clearing database currently is not one transaction

                val group = mapper.local2Core(groupEntity)
                val contactsByUser = contacts.groupBy { it.contactUserId }
                val mappedMembers = members.map { member ->
                    val memberLocations = locations.filter { it.memberId == member.id }
                    memberMapper.local2Core(member, memberLocations, contactsByUser[member.userId].orEmpty(), group)
                }

                UserGroupWithMembers(
                    group = mapper.local2Core(groupEntity),
                    members = mappedMembers
                )
            } else null
        }
    }

    suspend fun getGroupWithMembersOnce(groupId: String): UserGroupWithMembers? {
        val groupEntity = database.groupRelatedDao.getGroupOnce(groupId = groupId)
        val members = database.groupRelatedDao.getAllMembersForGroupOnce(groupId = groupId)
        val locations = database.groupRelatedDao.getMemberLocationsForGroupOnce(groupId = groupId)
        val contacts = database.contactDao.getAllOnce()

        if (groupEntity != null && members.isNotEmpty()) {
            val group = mapper.local2Core(groupEntity)
            val contactsByUser = contacts.groupBy { it.contactUserId }
            val mappedMembers = members.map { member ->
                val memberLocations = locations.filter { it.memberId == member.id }
                memberMapper.local2Core(member, memberLocations, contactsByUser[member.userId].orEmpty(), group)
            }

            return UserGroupWithMembers(
                group = mapper.local2Core(groupEntity),
                members = mappedMembers
            )
        } else {
            return null
        }
    }

    fun getAllGroupsWithMetadata(): Flow<List<UserGroupWithMetadata>> {
        return database.groupRelatedDao.getAllGroups()
            .flatMapLatest { groups ->
                if(groups.isEmpty()) {
                    flowOf(emptyList())
                } else {
                    val flows = groups.map {
                        val group = mapper.local2Core(it)
                        combine(
                            database.groupRelatedDao.getMember(groupId = group.id, userId = appPrefs.userId)
                                .filterNotNull(),
                            memberLocal.getMemberCountInGroup(group.id)
                                .distinctUntilChanged(),
                            database.groupRelatedDao.getLocationCountForUsersInGroup(groupId = group.id)
                                .filterNotNull()
                                .distinctUntilChanged(),
                            database.groupRelatedDao.getPlacesCountForGroup(group.id)
                                .filterNotNull()
                                .distinctUntilChanged(),
                            database.groupRelatedDao.getPrivacyZonesCountForGroup(group.id, appPrefs.userId)
                                .filterNotNull()
                                .distinctUntilChanged(),
                        ) { currentUserMember, memberCount, devicesPerMember, placesCount, privacyZonesCount ->
                            UserGroupWithMetadata(
                                group = group,
                                memberCount = memberCount,
                                placesCount = placesCount,
                                privacyZonesCount = privacyZonesCount,
                                devicesPerMember = devicesPerMember,
                                verification = memberMapper.local2Core(
                                    member = currentUserMember,
                                    memberLocations = emptyList(),
                                    memberRelatedContacts = emptyList(),
                                    group = group
                                ).member.verificationResult
                            )
                        }
                    }
                    combine(flows) {
                        it.toList()
                    }
                }
            }
            .distinctFlowOfList()
            .map { it.sortedBy { it.name } }
    }

    fun getGroupsCount(): Flow<Int?> {
        return database.groupRelatedDao.getGroupsCount()
    }

    fun getMemberRawPresentation(group: UserGroup?, memberId: String): Flow<Pair<MemberWithLocationsRaw, MemberModelWithLocations>> {
        return combine(
            database.groupRelatedDao.getMemberById(memberId = memberId).filterNotNull(),
            database.groupRelatedDao.getMemberLocations(memberId = memberId),
            database.contactDao.observeAll(),
        ) { member, locations, contacts ->
            val group = group ?: getGroupOnce(member.groupId)!!
            val memberContacts = contacts.filter { it.contactUserId == member.userId }
            val raw = memberMapper.local2Remote(member, locations, memberContacts)
            val core = memberMapper.local2Core(member, locations, memberContacts, group)
            raw to core
        }
    }

    fun getMemberWithLocationsAndGroup(groupId: String, memberUserId: String): Flow<MemberModelWithLocationsAndGroup?> {
        return combine(
            getGroupWithoutMembers(groupId = groupId),
            database.groupRelatedDao.getMember(groupId = groupId, userId = memberUserId).filterNotNull(),
            database.groupRelatedDao.getMemberLocations(groupId = groupId, userId = memberUserId),
            database.contactDao.observeForUser(contactUserId = memberUserId),
        ) { group, member, locations, contacts ->
            MemberModelWithLocationsAndGroup(
                group = group,
                member = memberMapper.local2Core(member = member, memberLocations = locations, memberRelatedContacts = contacts, group = group)
            )
        }
    }

    fun getMembersWithGroupForUser(userId: String): Flow<List<MemberModelWithLocationsAndGroup>> {
        return combine(
            database.groupRelatedDao.getAllGroups(),
            database.groupRelatedDao.getAllMembersForUser(userId = userId),
            database.contactDao.observeForUser(contactUserId = userId),
        ) { groupEntities, members, contacts ->
            val groups = groupEntities.map { mapper.local2Core(it) }.associateBy { it.id }
            members.mapNotNull { member ->
                val group = groups[member.groupId] ?: return@mapNotNull null
                MemberModelWithLocationsAndGroup(
                    group = group,
                    member = memberMapper.local2Core(member, emptyList(), contacts, group)
                )
            }
        }
    }

    suspend fun getMemberModelsForUser(userId: String): List<MemberModel> {
        val contacts = database.contactDao.getForUserOnce(contactUserId = userId)
        return database.groupRelatedDao.getAllMembersForUserOnce(userId = userId).map {
            val group = getGroupOnce(it.groupId)!!
            memberMapper.local2Core(it, emptyList(), contacts, group).member
        }
    }

    suspend fun getMemberOnce(groupId: String, userId: String): MemberModel? {
        return database.groupRelatedDao.getMemberOnce(
            groupId = groupId,
            userId = userId
        )?.let {
            val group = getGroupOnce(it.groupId)!!
            memberMapper.local2Core(it, emptyList(), database.contactDao.getForUserOnce(contactUserId = userId), group).member
        }
    }

    suspend fun getMemberNameOnce(groupId: String, userId: String): String? {
        return database.groupRelatedDao.getMemberOnce(
            groupId = groupId,
            userId = userId
        )?.let {
            val member = memberMapper.local2Remote(it, emptyList(), database.contactDao.getForUserOnce(contactUserId = userId)).member
            member.contactRaw?.let { memberMapper.coreMapper.getContact(it).data.data?.name }
                ?: memberMapper.coreMapper.getMemberData(
                    model = member,
                    // Not doing verification here since we just need a name, regardless of the status
                    verification = VerificationResult.Verified,
                    groupOwnerUserId = getGroupOwnerId(groupId = groupId)
                ).data?.name
        }
    }

    suspend fun getGroupOwnerId(groupId: String): String? {
        return database.groupRelatedDao.getGroupOwnerUserId(groupId)
    }

    suspend fun getGroupOnce(groupId: String): UserGroup? {
        return database.groupRelatedDao.getGroupOnce(groupId = groupId)
            ?.let { mapper.local2Core(it) }
    }

    suspend fun deleteGroup(groupId: String) {
        database.groupRelatedDao.deleteAllGroupDataForGroup(groupId = groupId)
    }

    suspend fun removeMember(groupId: String, userId: String) {
        database.groupRelatedDao.removeMemberDataFromGroup(groupId = groupId, userId = userId)
    }

    suspend fun deletePlace(placeId: String) {
        database.groupRelatedDao.deletePlaceData(placeId = placeId)
    }
}