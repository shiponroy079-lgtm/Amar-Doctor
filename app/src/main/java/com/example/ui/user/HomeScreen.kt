package com.example.ui.user

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.BannerEntity
import com.example.data.DiseaseEntity
import com.example.data.DoctorEntity
import com.example.data.FormatUtils
import com.example.data.HealthcareCatalog
import com.example.data.HospitalEntity
import com.example.data.SettingsEntity
import com.example.data.SpecialtyEntity
import com.example.ui.components.AppLogoBadge
import com.example.ui.components.MetricCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AccentBlueBg
import com.example.ui.theme.AccentTeal
import com.example.ui.theme.AccentTealBg
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MintContainer
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    settings: SettingsEntity,
    doctors: List<DoctorEntity>,
    hospitals: List<HospitalEntity>,
    banners: List<BannerEntity>,
    specialties: List<SpecialtyEntity>,
    diseases: List<DiseaseEntity>,
    onSearchSubmit: (String) -> Unit,
    onSpecialtyClick: (String) -> Unit,
    onSeeAllDiseases: () -> Unit,
    onSeeAllDoctors: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var searchText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Dynamic Emerald Header + App Name + Logo + Search Box
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(colors = listOf(EmeraldDeep, EmeraldPrimary)),
                        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            if (settings.locationBadge.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White.copy(alpha = 0.18f),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocationOn,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp),
                                        )
                                        Text(
                                            text = settings.locationBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                        )
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                            }
                            Text(
                                text = settings.appName,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                            if (settings.homeSubtitle.isNotBlank()) {
                                Text(
                                    text = settings.homeSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f),
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        AppLogoBadge(
                            logoUrl = settings.appLogoUrl,
                            appName = settings.appName,
                            size = 50.dp,
                        )
                    }

                    OutlinedTextField(
                        value = searchText,
                        onValueChange = { searchText = it },
                        placeholder = {
                            Text(
                                text = settings.searchPlaceholder,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "খুঁজুন",
                                tint = EmeraldPrimary,
                            )
                        },
                        trailingIcon = {
                            if (searchText.isNotBlank()) {
                                Surface(
                                    onClick = { onSearchSubmit(searchText.trim()) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = EmeraldPrimary,
                                    modifier = Modifier
                                        .padding(end = 6.dp)
                                        .height(34.dp),
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 10.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "খুঁজুন",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                        )
                                    }
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = { onSearchSubmit(searchText.trim()) },
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_search_input"),
                    )
                }
            }
        }

        // Dynamic Active Banner Slider
        if (banners.isNotEmpty()) {
            item {
                val pagerState = rememberPagerState(pageCount = { banners.size })
                LaunchedEffect(banners.size) {
                    if (banners.size > 1) {
                        while (true) {
                            delay(4000)
                            val next = (pagerState.currentPage + 1) % banners.size
                            pagerState.animateScrollToPage(next)
                        }
                    }
                }
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HorizontalPager(
                        state = pagerState,
                        pageSpacing = 12.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) { page ->
                        val banner = banners[page]
                        val model = HealthcareCatalog.resolveImageModel(
                            banner.imageUrl,
                            R.drawable.img_health_banner,
                        )
                        val previewPainter = if (LocalInspectionMode.current) {
                            painterResource(R.drawable.img_health_banner)
                        } else {
                            null
                        }
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 8.5f)
                                .clickable(enabled = banner.link.isNotBlank()) {
                                    FormatUtils.openSafeUrl(context, banner.link)
                                },
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                AsyncImage(
                                    model = model,
                                    contentDescription = banner.title,
                                    placeholder = previewPainter ?: painterResource(R.drawable.img_health_banner),
                                    error = painterResource(R.drawable.img_health_banner),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color.Transparent, EmeraldDeep.copy(alpha = 0.85f)),
                                            ),
                                        ),
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(16.dp),
                                ) {
                                    if (settings.bannerBadgeText.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = EmeraldPrimary,
                                        ) {
                                            Text(
                                                text = settings.bannerBadgeText,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            )
                                        }
                                        Spacer(Modifier.height(6.dp))
                                    }
                                    Text(
                                        text = banner.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }

                    if (banners.size > 1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            repeat(banners.size) { index ->
                                val isActive = pagerState.currentPage == index
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 3.dp)
                                        .height(6.dp)
                                        .width(if (isActive) 20.dp else 6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isActive) EmeraldPrimary else EmeraldPrimary.copy(alpha = 0.25f),
                                        ),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Dynamic Stats Row (only active counts)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricCard(
                    label = "মোট ডাক্তার",
                    value = FormatUtils.toBengaliDigits(doctors.size),
                    icon = Icons.Rounded.PersonSearch,
                    iconTint = EmeraldPrimary,
                    iconBg = MintContainer,
                    modifier = Modifier.weight(1f),
                )
                MetricCard(
                    label = "মোট হাসপাতাল",
                    value = FormatUtils.toBengaliDigits(hospitals.size),
                    icon = Icons.Rounded.Apartment,
                    iconTint = AccentTeal,
                    iconBg = AccentTealBg,
                    modifier = Modifier.weight(1f),
                )
                MetricCard(
                    label = "বিশেষজ্ঞ বিভাগ",
                    value = FormatUtils.toBengaliDigits(specialties.size),
                    icon = Icons.Rounded.Category,
                    iconTint = AccentBlue,
                    iconBg = AccentBlueBg,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Dynamic Common Diseases Horizontal List
        if (settings.showDiseasesSection && diseases.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(
                        title = settings.diseasesSectionTitle,
                        actionLabel = "সব দেখুন",
                        onActionClick = onSeeAllDiseases,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(diseases.take(8), key = { it.id }) { disease ->
                            Card(
                                onClick = { onSpecialtyClick(disease.specialty) },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.width(196.dp),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MintContainer,
                                    ) {
                                        Text(
                                            text = disease.specialty,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = EmeraldDark,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                    Text(
                                        text = disease.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = disease.symptoms,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = "ডাক্তার দেখুন",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = EmeraldPrimary,
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = null,
                                            tint = EmeraldPrimary,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Dynamic Specialist Departments Grid
        if (specialties.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SectionHeader(
                        title = settings.specialtiesSectionTitle,
                        actionLabel = "সব ডাক্তার",
                        onActionClick = onSeeAllDoctors,
                    )
                    specialties.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            rowItems.forEach { specialty ->
                                val doctorCount = doctors.count { it.specialty == specialty.name }
                                val (fgColor, bgColor) = HealthcareCatalog.resolveColors(specialty.colorKey)
                                val icon = HealthcareCatalog.resolveIcon(specialty.iconKey)
                                Card(
                                    onClick = { onSpecialtyClick(specialty.name) },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("specialty_card_${specialty.name}"),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(bgColor),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = specialty.name,
                                                tint = fgColor,
                                                modifier = Modifier.size(22.dp),
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = specialty.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = if (doctorCount > 0) {
                                                    "${FormatUtils.toBengaliDigits(doctorCount)} জন ডাক্তার"
                                                } else {
                                                    specialty.subtitle.ifBlank { "ডাক্তার দেখুন" }
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Dynamic Active Hospitals List
        if (settings.showHospitalsSection && hospitals.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SectionHeader(title = settings.hospitalsSectionTitle)
                    hospitals.forEach { hospital ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MintContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Apartment,
                                        contentDescription = null,
                                        tint = EmeraldPrimary,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = hospital.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = hospital.address,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = FormatUtils.toBengaliDigits(hospital.phone),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                                if (settings.showCallButton && hospital.phone.isNotBlank()) {
                                    Surface(
                                        onClick = { FormatUtils.openDialer(context, hospital.phone) },
                                        shape = CircleShape,
                                        color = MintContainer,
                                        modifier = Modifier.size(48.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Phone,
                                                contentDescription = "হাসপাতালে কল করুন",
                                                tint = EmeraldPrimary,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
