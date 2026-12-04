package fr.unilasalle.pleinmalin.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.unilasalle.pleinmalin.ui.components.GlassSurface
import fr.unilasalle.pleinmalin.ui.theme.BrandRedLight

/** Hauteur de la barre flottante : les écrans réservent cet espace en bas de leur contenu. */
val FloatingNavBarHeight = 72.dp
val NavBarMargin = 16.dp
val NavRailWidth = 96.dp

/**
 * Barre de navigation flottante en verre (téléphone).
 * Le contenu défile derrière elle et apparaît flouté.
 */
@Composable
fun FloatingNavBar(
    selected: (TopLevelDestination) -> Boolean,
    onTabClick: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    GlassSurface(
        modifier = modifier,
        shape = CircleShape,
        contentPadding = PaddingValues(6.dp)
    ) {
        Row(
            modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            TopLevelDestination.entries.forEach { tab ->
                NavItem(
                    tab = tab,
                    selected = selected(tab),
                    onClick = { onTabClick(tab) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/** Rail de navigation vertical en verre (tablette, grand écran). */
@Composable
fun FloatingNavRail(
    selected: (TopLevelDestination) -> Boolean,
    onTabClick: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    GlassSurface(
        modifier = modifier.width(NavRailWidth),
        shape = MaterialTheme.shapes.extraLarge,
        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 6.dp)
    ) {
        Column(
            modifier = Modifier.selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TopLevelDestination.entries.forEach { tab ->
                NavItem(tab = tab, selected = selected(tab), onClick = { onTabClick(tab) })
            }
        }
    }
}

/** Un onglet : icône + libellé, pastille rouge clair quand il est sélectionné. */
@Composable
private fun NavItem(
    tab: TopLevelDestination,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "navItemColor"
    )
    Column(
        modifier = modifier
            // Coins modérés : un grand arrondi rognerait le libellé sur les côtés
            .clip(MaterialTheme.shapes.small)
            // selectable + Role.Tab : TalkBack annonce "onglet, sélectionné"
            .selectable(selected = selected, onClick = onClick, role = Role.Tab)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(if (selected) BrandRedLight else BrandRedLight.copy(alpha = 0f))
                .padding(horizontal = 16.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(tab.iconRes),
                contentDescription = null,   // le libellé juste en dessous suffit
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )
        }
        Text(
            text = stringResource(tab.labelRes),
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
