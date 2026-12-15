package com.example.madicare.UI.familymemeber.addmeber.family

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.madicare.R
import com.example.madicare.util.safePainterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.madicare.ui.theme.*

// ==========================================
// COLORS
// ==========================================
private val FMist = HomeMist
private val FTint = HomeTint
private val FTintDeep = HomeTintDeep
private val FDeep = HomeDeep
private val FTeal = HomeTeal
private val FAmber = HomeAmber
private val FAmberText = HomeAmberText
private val FSoft = FDeep.copy(alpha = 0.58f)
private val FRed = Color(0xFFE5484D)

// ==========================================
// HELPERS
// ==========================================
private fun Modifier.famBounceClick(onClick: () -> Unit): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.96f else 1f,
        spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
        label = "press"
    )
    this
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .clickable(interactionSource = source, indication = null, onClick = onClick)
}

@Composable
private fun CircleIconButton(
    onClick: () -> Unit,
    background: Color = Color.White,
    content: @Composable () -> Unit
) {
    Box(
        Modifier
            .size(44.dp)
            .famBounceClick(onClick)
            .shadow(
                6.dp, CircleShape,
                ambientColor = FDeep.copy(alpha = 0.12f), spotColor = FDeep.copy(alpha = 0.2f)
            )
            .clip(CircleShape)
            .background(background),
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
private fun Avatar(member: FamilyMember, size: Int = 54) {
    Box(
        Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(FTint),
        contentAlignment = Alignment.Center
    ) {
        if (member.avatarRes != null) {
            Image(
                painter = safePainterResource(member.avatarRes ?: R.drawable.user, R.drawable.user),
                contentDescription = member.name,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                member.name.trim().take(1).uppercase(),
                fontSize = (size / 2.4f).sp,
                fontWeight = FontWeight.ExtraBold,
                color = FDeep
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = FDeep)
}

@Composable
fun FamilyCareRoute(
    viewModel: FamilyCareViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onInviteMemberClick: () -> Unit = {},
    onMemberClick: (Long) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearMessage()
        }
    }

    val familyMembers = uiState.familyMembers.map { profile ->
        FamilyMember(
            id = profile.id.toString(),
            name = "${profile.person_Frist_nameval} ${profile.person_Last_name}",
            relation = profile.allergies?.ifBlank { profile.profileType } ?: profile.profileType,
            sharingOn = true,
            notificationsOn = true
        )
    }

    FamilyCareContent(
        members = familyMembers,
        onBack = onBackClick,
        onInviteClick = onInviteMemberClick,
        onMemberClick = { idStr ->
            idStr.toLongOrNull()?.let { onMemberClick(it) }
        }
    )
}

// ==========================================
// SCREEN 1: FAMILY CARE (Stateful Route)
// ==========================================
@Composable
fun FamilyCareScreen(
    viewModel: FamilyViewModel = viewModel(),
    onBack: () -> Unit = {},
    onInviteClick: () -> Unit = {},
    onMemberClick: (String) -> Unit = {},
    onMemberMenuClick: (String) -> Unit = {},
    emptyImageRes: Int? = null
) {
    FamilyCareRoute(
        onBackClick = onBack,
        onInviteMemberClick = onInviteClick,
        onMemberClick = { id -> onMemberClick(id.toString()) }
    )
}

// ==========================================
// SCREEN 1: FAMILY CARE (Stateless UI)
// ==========================================
@Composable
fun FamilyCareContent(
    members: List<FamilyMember>,
    onBack: () -> Unit = {},
    onInviteClick: () -> Unit = {},
    onMemberClick: (String) -> Unit = {},
    onMemberMenuClick: (String) -> Unit = {},
    emptyImageRes: Int? = null
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(FMist)
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 130.dp)
    ) {
        // top bar
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleIconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = FDeep, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(14.dp))
            Text(
                "Family Care",
                fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = FDeep,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(26.dp))
        SectionTitle("Connected Members")
        Spacer(Modifier.height(12.dp))

        if (members.isEmpty()) {
            // SHOW EMPTY STATE
            EmptyFamilyState(
                onInviteClick = onInviteClick,
                emptyImageRes = emptyImageRes
            )
        } else {
            // SHOW MEMBER LIST
            members.forEach { member ->
                MemberCard(
                    member = member,
                    onClick = { onMemberClick(member.id) },
                    onMenuClick = { onMemberMenuClick(member.id) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // invite button
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .famBounceClick(onInviteClick)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .border(1.dp, FTintDeep, RoundedCornerShape(20.dp)),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Add, null, tint = FDeep, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Invite Family Member", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = FDeep)
            }
        }

        Spacer(Modifier.height(28.dp))
        SectionTitle("What they get notified")
        Spacer(Modifier.height(12.dp))

        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(FTint.copy(alpha = 0.7f))
              //  .padding(vertical = 6.dp)
        ) {
            NotifyRow(Icons.Outlined.Medication, FTeal, "When you take a medicine")
            NotifyRow(Icons.Outlined.Warning, FAmber, "When a dose is not confirmed")
            NotifyRow(Icons.Outlined.NotificationsActive, Color(0xFFF59E0B), "When medicine is running low")
            NotifyRow(Icons.Outlined.Block, FRed, "When a medicine is finished")
        }
    }
}

// ==========================================
// EMPTY STATE COMPOSABLE
// ==========================================
@Composable
private fun EmptyFamilyState(
    onInviteClick: () -> Unit,
    emptyImageRes: Int? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Rounded-corner image container
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(FTint),
            contentAlignment = Alignment.Center
        ) {
            if (emptyImageRes != null) {
                Image(
                    painter = safePainterResource(emptyImageRes, R.drawable.user),
                    contentDescription = "No family members",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                // Fallback illustration when no drawable is supplied
                Icon(
                    painter = painterResource(R.drawable.family),
                    contentDescription = "No members",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(64.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "No Family Members Yet",
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = FDeep
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Invite your family to keep track of their health and medicines together.",
            fontSize = 14.sp,
            color = FSoft,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Big Invite Button
        Row(
            Modifier
                .height(52.dp)
                .famBounceClick(onInviteClick)
                .clip(RoundedCornerShape(26.dp))
                .background(FTeal)
                .padding(horizontal = 32.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.GroupAdd, null, tint = Color.White, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Invite Family Member",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

// ==========================================
// SCREEN 2: MEMBER STATUS (Stateful Route)
// ==========================================
@Composable
fun MemberStatusScreen(
    viewModel: FamilyViewModel = viewModel(),
    onBack: () -> Unit = {}
) {
    val state by viewModel.memberStatus.collectAsState()

    state?.let {
        MemberStatusContent(state = it, onBack = onBack)
    }
}

// ==========================================
// SCREEN 2: MEMBER STATUS (Stateless UI)
// ==========================================
@Composable
fun MemberStatusContent(
    state: MemberStatusUiState,
    onBack: () -> Unit = {}
) {
    var tab by remember { mutableIntStateOf(0) }

    Column(
        Modifier
            .fillMaxSize()
            .background(FMist)
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 130.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircleIconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = FDeep, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Avatar(state.member, size = 50)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(state.member.name, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = FDeep)
                Text(state.dateText, fontSize = 13.sp, color = FSoft)
            }
        }

        Spacer(Modifier.height(20.dp))
        SegmentedTabs(listOf("Today", "Week", "Month"), tab) { tab = it }

        Spacer(Modifier.height(22.dp))
        SectionTitle("Today's Medicine Status")
        Spacer(Modifier.height(10.dp))

        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .padding(vertical = 6.dp)
        ) {
            state.doses.forEach { DoseRow(it) }
        }

        Spacer(Modifier.height(24.dp))
        SectionTitle("Medicine Stock")
        Spacer(Modifier.height(10.dp))

        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .padding(vertical = 6.dp)
        ) {
            state.stocks.forEach { StockRow(it) }
        }
    }
}

// ==========================================
// COMPONENT PIECES
// ==========================================
@Composable
private fun MemberCard(member: FamilyMember, onClick: () -> Unit, onMenuClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .famBounceClick(onClick)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Avatar(member)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(member.name, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = FDeep)
            Text(member.relation, fontSize = 12.sp, color = FSoft)
            Spacer(Modifier.height(6.dp))
            val isPatient = member.relation.contains("Patient", ignoreCase = true)
            val on = if (isPatient) member.sharingOn else member.notificationsOn
            val label = if (isPatient) "Sharing: " else "Notifications: "
            StatusDotText(label + if (on) "On" else "Off", on)
        }
        Box(
            Modifier
                .size(36.dp)
                .clip(CircleShape)
                .clickable(onClick = onMenuClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.MoreVert, "Menu", tint = FDeep, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun StatusDotText(text: String, on: Boolean) {
    val c = if (on) FTeal else FSoft
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(c),
            contentAlignment = Alignment.Center
        ) {
            if (on) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(10.dp))
        }
        Spacer(Modifier.width(6.dp))
        Text(text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = c)
    }
}

@Composable
private fun NotifyRow(icon: ImageVector, tint: Color, text: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(tint.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Text(text, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = FDeep)
    }
}

@Composable
private fun SegmentedTabs(items: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(FTint)
            .padding(4.dp)
    ) {
        items.forEachIndexed { i, label ->
            val on = i == selected
            val bg by animateColorAsState(if (on) FTeal else Color.Transparent, tween(250), label = "tabBg")
            Box(
                Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(50))
                    .background(bg)
                    .clickable { onSelect(i) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                    color = if (on) Color.White else FDeep
                )
            }
        }
    }
}

@Composable
private fun DoseRow(dose: MemberDose) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val iconColor = when (dose.status) {
            DoseStatus.TAKEN -> FTeal
            DoseStatus.WAITING -> FAmber
            DoseStatus.MISSED -> FRed
        }
        Box(
            Modifier
                .size(24.dp)
                .clip(CircleShape)
                .then(
                    if (dose.status == DoseStatus.TAKEN) Modifier.background(FTeal)
                    else Modifier.border(2.dp, iconColor, CircleShape)
                ),
            contentAlignment = Alignment.Center
        ) {
            when (dose.status) {
                DoseStatus.TAKEN -> Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(15.dp))
                DoseStatus.WAITING -> Icon(Icons.Outlined.Schedule, null, tint = iconColor, modifier = Modifier.size(14.dp))
                DoseStatus.MISSED -> Text("!", color = iconColor, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            dose.time, fontSize = 13.sp, color = FSoft,
            modifier = Modifier.width(62.dp)
        )
        Column(Modifier.weight(1f)) {
            Text(dose.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = FDeep)
            Text(dose.frequency, fontSize = 12.sp, color = FSoft)
        }
        StatusChip(dose.status)
    }
}

@Composable
private fun StatusChip(status: DoseStatus) {
    val (label, bg, fg) = when (status) {
        DoseStatus.TAKEN -> Triple("Taken", FTeal.copy(alpha = 0.14f), FTeal)
        DoseStatus.WAITING -> Triple("Waiting", FAmber.copy(alpha = 0.25f), FAmberText)
        DoseStatus.MISSED -> Triple("Missed", FRed.copy(alpha = 0.14f), FRed)
    }
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (status == DoseStatus.TAKEN) {
            Icon(Icons.Filled.Check, null, tint = fg, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = fg)
    }
}

@Composable
private fun StockRow(stock: MedicineStock) {
    val color = when {
        stock.percent >= 50 -> FTeal
        stock.percent >= 30 -> FAmber
        else -> FRed
    }
    val progress by animateFloatAsState(
        stock.percent / 100f, tween(800), label = "stock"
    )
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.Medication, null, tint = color, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stock.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = FDeep)
                Text("${stock.percent}%", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = FSoft)
            }
            Text("${stock.left} / ${stock.total}", fontSize = 12.sp, color = FSoft)
            Spacer(Modifier.height(6.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(FTint)
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(color)
                )
            }
        }
    }
}

// ==========================================
// PREVIEWS (Using local mock data)
// ==========================================
private val previewMembers = listOf(
    FamilyMember(
        "1",
        "Ramesh Das",
        "You - Patient",
        sharingOn = true
    ),
    FamilyMember(
        "2",
        "Maa",
        "Family Member",
        notificationsOn = true
    )
)

private val previewStatus =
    MemberStatusUiState(
        member = previewMembers[0],
        dateText = "Today, 28 Oct 2026",
        doses = listOf(
            MemberDose(
                "Paracetamol",
                "Daily",
                "8:00 AM",
                DoseStatus.TAKEN
            ),
            MemberDose(
                "Vitamin D3",
                "Daily",
                "2:00 PM",
                DoseStatus.WAITING
            ),
            MemberDose(
                "BP Medicine",
                "Daily",
                "8:00 PM",
                DoseStatus.WAITING
            )
        ),
        stocks = listOf(
            MedicineStock(
                "Paracetamol",
                20,
                30
            ),
            MedicineStock(
                "Vitamin D3",
                15,
                30
            ),
            MedicineStock(
                "BP Medicine",
                8,
                30
            )
        )
    )

@Preview(showBackground = true, device = "id:pixel_5", name = "Family Care (With Members)")
@Composable
fun PreviewFamilyCare() {
    MaterialTheme {
        FamilyCareContent(members = previewMembers)
    }
}

@Preview(showBackground = true, device = "id:pixel_5", name = "Family Care (Empty State)")
@Composable
fun PreviewFamilyCareEmpty() {
    MaterialTheme {
        FamilyCareContent(members = emptyList())
    }
}



@Preview(showBackground = true, device = "id:pixel_5", name = "Member Status")
@Composable
fun PreviewMemberStatus() {
    MaterialTheme {
        MemberStatusContent(state = previewStatus)
    }
}