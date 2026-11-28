package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.LocalAppStrings
import com.example.model.CardRarity
import com.example.model.ElementType
import com.example.model.MonsterAbility
import com.example.model.MonsterCard
import com.example.ui.components.MonsterCardTile
import com.example.ui.components.elementColor
import com.example.ui.components.rarityColor
import com.example.ui.theme.ArcaneCyan
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.MistSlate
import com.example.ui.theme.ObsidianAbyss
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.RarityModi
import com.example.ui.theme.SolarGold
import com.example.viewmodel.HomeDashboardData

@Composable
fun GrimoireScreen(
    data: HomeDashboardData,
    onSelectCard: (MonsterCard) -> Unit,
    onOpenShop: () -> Unit
) {
    val s = LocalAppStrings.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedElement by remember { mutableStateOf<ElementType?>(null) }
    var selectedRarity by remember { mutableStateOf<CardRarity?>(null) }
    var selectedAbility by remember { mutableStateOf<MonsterAbility?>(null) }
    var onlyDeck by remember { mutableStateOf(false) }

    val filteredCards = remember(
        data.cards,
        searchQuery,
        selectedElement,
        selectedRarity,
        selectedAbility,
        onlyDeck,
        s
    ) {
        val q = searchQuery.trim()
        data.cards.filter { card ->
            val elemMatch = selectedElement == null || card.element == selectedElement
            val rarityMatch = selectedRarity == null || card.rarity == selectedRarity
            val abilityMatch = selectedAbility == null || card.ability == selectedAbility
            val deckMatch = !onlyDeck || card.inDeck
            val queryMatch = q.isEmpty() ||
                card.name.contains(q, ignoreCase = true) ||
                card.displayName.contains(q, ignoreCase = true) ||
                card.title.contains(q, ignoreCase = true) ||
                s.abilityName(card.ability).contains(q, ignoreCase = true) ||
                s.elementName(card.element).contains(q, ignoreCase = true)
            elemMatch && rarityMatch && abilityMatch && deckMatch && queryMatch
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 156.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.grimoireTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = SolarGold
                        )
                        Text(
                            text = s.grimoireSubtitle(data.cards.count { it.unlocked }, data.cards.size),
                            style = MaterialTheme.typography.bodySmall,
                            color = MistSlate
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onOpenShop,
                            shape = RoundedCornerShape(12.dp),
                            color = SolarGold,
                            modifier = Modifier.testTag("open_shop_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ShoppingBag,
                                    contentDescription = s.shopButton,
                                    tint = ObsidianAbyss,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = s.shopButton,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ObsidianAbyss,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ObsidianCard,
                            border = BorderStroke(1.dp, ArcaneCyan)
                        ) {
                            Text(
                                text = "${s.deckLabel} ${data.deck.size}/6",
                                style = MaterialTheme.typography.labelMedium,
                                color = ArcaneCyan,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = s.grimoireSearchHint,
                            tint = ArcaneCyan
                        )
                    },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = s.close,
                                    tint = MistSlate
                                )
                            }
                        }
                    } else null,
                    placeholder = { Text(s.grimoireSearchHint) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("grimoire_search_input")
                )

                Spacer(Modifier.height(10.dp))

                // 5 Collections Filter Row (Normale, Rare, Épique [Payant], Légende [Payant], Modi [Payant])
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedRarity == null && !onlyDeck && selectedElement == null && selectedAbility == null && searchQuery.isBlank(),
                            onClick = {
                                searchQuery = ""
                                selectedRarity = null
                                selectedElement = null
                                selectedAbility = null
                                onlyDeck = false
                            },
                            label = { Text(s.grimoireFilterAll) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SolarGold,
                                selectedLabelColor = ObsidianAbyss
                            )
                        )
                    }
                    items(CardRarity.entries) { rarity ->
                        val rColor = rarityColor(rarity)
                        FilterChip(
                            selected = selectedRarity == rarity,
                            onClick = {
                                selectedRarity = if (selectedRarity == rarity) null else rarity
                            },
                            leadingIcon = if (rarity.isPaidCollection) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = s.paidBadge,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            } else null,
                            label = {
                                val suffix = if (rarity.isPaidCollection) " · ${s.paidBadge}" else ""
                                Text("${s.rarityName(rarity)}$suffix")
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = rColor,
                                selectedLabelColor = ObsidianAbyss,
                                selectedLeadingIconColor = ObsidianAbyss
                            ),
                            modifier = Modifier.testTag("collection_chip_${rarity.name.lowercase()}")
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                // Element & Deck Filter Row
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = onlyDeck,
                            onClick = { onlyDeck = !onlyDeck },
                            label = { Text(s.grimoireFilterDeck) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ArcaneCyan,
                                selectedLabelColor = ObsidianAbyss
                            )
                        )
                    }
                    items(ElementType.entries) { elem ->
                        val elemColor = elementColor(elem)
                        FilterChip(
                            selected = selectedElement == elem,
                            onClick = {
                                selectedElement = if (selectedElement == elem) null else elem
                            },
                            label = { Text(s.elementName(elem)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = elemColor,
                                selectedLabelColor = ObsidianAbyss
                            )
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                // Ability Filter Row
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MonsterAbility.entries) { ability ->
                        FilterChip(
                            selected = selectedAbility == ability,
                            onClick = {
                                selectedAbility = if (selectedAbility == ability) null else ability
                            },
                            label = { Text(s.abilityName(ability)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RarityModi,
                                selectedLabelColor = FrostWhite
                            )
                        )
                    }
                }

                if (selectedRarity?.isPaidCollection == true) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        onClick = onOpenShop,
                        shape = RoundedCornerShape(12.dp),
                        color = RarityModi.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, rarityColor(selectedRarity!!).copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = s.paidCollectionNotice,
                                style = MaterialTheme.typography.bodySmall,
                                color = FrostWhite,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = s.shopButton,
                                style = MaterialTheme.typography.labelMedium,
                                color = SolarGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        if (filteredCards.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, ObsidianBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${s.grimoireTitle}: 0 / ${data.cards.size}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MistSlate
                        )
                    }
                }
            }
        } else {
            items(filteredCards, key = { it.id }) { card ->
                MonsterCardTile(
                    card = card,
                    onClick = { onSelectCard(card) }
                )
            }
        }
    }
}
