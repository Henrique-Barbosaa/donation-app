package io.solidar.donation.ui.donation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.readBytes
import io.solidar.donation.ui.components.AppIcons
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.decodeToImageBitmap

private const val PROPORCAO_PREVIA = 4f / 3f

/** Cartão de foto da doação: abre a galeria, mostra a prévia e permite trocar ou remover. */
@Composable
fun CartaoFotoDoacao(
    imagem: ImagemSelecionada?,
    onImagemSelecionada: (ImagemSelecionada) -> Unit,
    onRemoverImagem: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val escopo = rememberCoroutineScope()
    val seletor =
        rememberFilePickerLauncher(type = FileKitType.Image) { arquivo ->
            if (arquivo != null) {
                escopo.launch {
                    onImagemSelecionada(ImagemSelecionada(bytes = arquivo.readBytes(), nome = arquivo.name))
                }
            }
        }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Foto da doação",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() },
            )
            if (imagem == null) {
                SemFoto(onEscolher = { seletor.launch() })
            } else {
                ComFoto(imagem = imagem, onTrocar = { seletor.launch() }, onRemover = onRemoverImagem)
            }
        }
    }
}

@Composable
private fun SemFoto(onEscolher: () -> Unit) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable(role = Role.Button, onClickLabel = "Escolher foto da galeria", onClick = onEscolher)
                .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = AppIcons.Camera,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(32.dp),
            )
        }
        Text(
            text = "Toque para escolher uma foto da galeria (opcional).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ComFoto(
    imagem: ImagemSelecionada,
    onTrocar: () -> Unit,
    onRemover: () -> Unit,
) {
    val previa = remember(imagem) { runCatching { imagem.bytes.decodeToImageBitmap() }.getOrNull() }
    if (previa != null) {
        Image(
            bitmap = previa,
            contentDescription = "Prévia da foto escolhida",
            contentScale = ContentScale.Crop,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(PROPORCAO_PREVIA)
                    .clip(RoundedCornerShape(12.dp)),
        )
    }
    Text(
        text = imagem.nome,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onTrocar) { Text("Trocar foto") }
        TextButton(onClick = onRemover) { Text("Remover foto") }
    }
}
