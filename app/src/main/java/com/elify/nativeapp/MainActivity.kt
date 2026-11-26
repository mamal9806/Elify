package com.elify.nativeapp

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.net.Uri
import android.graphics.Rect
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.common.InputImage
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import java.io.InputStream
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ElifyApp() }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ElifyApp() {
    val context = LocalContext.current
    var original by remember { mutableStateOf<Bitmap?>(null) }
    var brightness by remember { mutableFloatStateOf(0f) }
    var contrast by remember { mutableFloatStateOf(1f) }
    var saturation by remember { mutableFloatStateOf(1f) }
    var warmth by remember { mutableFloatStateOf(0f) }
    var highlights by remember { mutableFloatStateOf(0f) }
    var shadows by remember { mutableFloatStateOf(0f) }
    var vibrance by remember { mutableFloatStateOf(0f) }
    var tint by remember { mutableFloatStateOf(0f) }
    var fade by remember { mutableFloatStateOf(0f) }
    var vignette by remember { mutableFloatStateOf(0f) }
    var sharpness by remember { mutableFloatStateOf(0f) }
    var grain by remember { mutableFloatStateOf(0f) }
    var dark by remember { mutableStateOf(false) }
    var activeSection by remember { mutableStateOf("Basic") }
    var faceRegions by remember { mutableStateOf<List<FaceRegion>>(emptyList()) }
    var faceDetectionStatus by remember { mutableStateOf("No face analyzed") }
    // Added native beauty controls (export processing; not AI segmentation)
    var eyeEnlarge by remember { mutableFloatStateOf(0f) }
    var lipColor by remember { mutableFloatStateOf(0f) }
    var lashBrow by remember { mutableFloatStateOf(0f) }
    var blush by remember { mutableFloatStateOf(0f) }
    var contour by remember { mutableFloatStateOf(0f) }
    var bodySlim by remember { mutableFloatStateOf(0f) }
    var bgPreset by remember { mutableStateOf("Original") }
    var stickerPreset by remember { mutableStateOf("None") }
    var beautyEffect by remember { mutableStateOf("None") }
    var stickerX by remember { mutableFloatStateOf(0.78f) }
    var stickerY by remember { mutableFloatStateOf(0.16f) }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null)
    var skinSmooth by remember { mutableFloatStateOf(0f) }
    var blemishReduce by remember { mutableFloatStateOf(0f) }
    var teethWhiten by remember { mutableFloatStateOf(0f) }
    var eyeBrighten by remember { mutableFloatStateOf(0f) }
    var noseNarrow by remember { mutableFloatStateOf(0f) }
    var jawSlim by remember { mutableFloatStateOf(0f) }

    fun resetAdjustments() {
        brightness=0f; contrast=1f; saturation=1f; warmth=0f; highlights=0f; shadows=0f
        vibrance=0f; tint=0f; fade=0f; vignette=0f; sharpness=0f; grain=0f
        skinSmooth=0f; blemishReduce=0f; teethWhiten=0f; eyeBrighten=0f; noseNarrow=0f; jawSlim=0f; eyeEnlarge=0f; lipColor=0f; lashBrow=0f; blush=0f; contour=0f; bodySlim=0f; bgPreset="Original"; stickerPreset="None"; beautyEffect="None"; stickerX=0.78f; stickerY=0.16f
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) try {
            context.contentResolver.openInputStream(uri)?.use { stream -> original = decodeBitmapScaled(stream) }
            resetAdjustments()
            faceRegions = emptyList()
            faceDetectionStatus = "Detecting faces…"
            original?.let { detectFaceRegions(it) { regions, status -> faceRegions = regions; faceDetectionStatus = status } }
        } catch (_: Exception) { Toast.makeText(context, "Could not open image", Toast.LENGTH_SHORT).show() }
    }

    LaunchedEffect(original, brightness, contrast, saturation, warmth, highlights, shadows, vibrance, tint, fade, vignette, sharpness, grain, skinSmooth, blemishReduce, teethWhiten, eyeBrighten, noseNarrow, jawSlim, eyeEnlarge, lipColor, lashBrow, blush, contour, bodySlim, bgPreset, stickerPreset, beautyEffect, stickerX, stickerY, faceRegions) {
        val source = original
        if (source == null) { previewBitmap = null } else {
            delay(90)
            val generated = withContext(Dispatchers.Default) {
                val maxPreview = 900
                val ratio = min(1f, maxPreview.toFloat()/max(source.width, source.height))
                val small = if (ratio < 1f) Bitmap.createScaledBitmap(source, (source.width*ratio).toInt().coerceAtLeast(1), (source.height*ratio).toInt().coerceAtLeast(1), true) else source
                val scaledFaces = faceRegions.map { f -> FaceRegion(f.left*ratio, f.top*ratio, f.right*ratio, f.bottom*ratio, f.leftEyeX?.times(ratio), f.leftEyeY?.times(ratio), f.rightEyeX?.times(ratio), f.rightEyeY?.times(ratio), f.mouthX?.times(ratio), f.mouthY?.times(ratio)) }
                val settings = ProcessingSettings(brightness,contrast,saturation,warmth,highlights,shadows,vibrance,tint,fade,vignette,sharpness,grain,skinSmooth,blemishReduce,teethWhiten,eyeBrighten,noseNarrow,jawSlim,eyeEnlarge,lipColor,lashBrow,blush,contour,bodySlim,bgPreset,stickerPreset,beautyEffect,scaledFaces,stickerX,stickerY)
                val processed = processBitmap(small, settings)
                if (small !== source) small.recycle()
                processed
            }
            val oldPreview=previewBitmap
            previewBitmap = generated
            if (oldPreview != null && oldPreview !== source) oldPreview.recycle()
        }
    }


    val previewMatrix = remember(brightness, contrast, saturation, warmth, highlights, shadows, vibrance, tint, fade) {
        // Compose preview matrix approximates the fast adjustments. Full export runs the complete pixel pipeline.
        val c = contrast
        val b = brightness * 255f + fade * 32f
        val w = warmth * 42f
        val t = tint * 28f
        val sat = saturation
        val lr = 0.213f; val lg = 0.715f; val lb = 0.072f
        val inv = 1f - sat
        val matrix = floatArrayOf(
            c*(inv*lr+sat), c*(inv*lg), c*(inv*lb), 0f, b+w+t,
            c*(inv*lr), c*(inv*lg+sat), c*(inv*lb), 0f, b-t,
            c*(inv*lr), c*(inv*lg), c*(inv*lb+sat), 0f, b-w-t,
            0f,0f,0f,1f,0f
        )
        ColorMatrix(matrix)
    }
    val previewFilter = remember(previewMatrix) { ColorFilter.colorMatrix(previewMatrix) }
    MaterialTheme(colorScheme = if (dark) darkColorScheme(primary=ComposeColor(0xFFB8A4FF), background=ComposeColor(0xFF111018), surface=ComposeColor(0xFF1C1924)) else lightColorScheme(primary=ComposeColor(0xFF7252D8), background=ComposeColor(0xFFF6F4FB), surface=ComposeColor.White)) {
        Scaffold(containerColor=MaterialTheme.colorScheme.background) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal=16.dp).verticalScroll(rememberScrollState())) {
                Row(Modifier.fillMaxWidth().padding(top=16.dp, bottom=10.dp), verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Elify", fontSize=31.sp, fontWeight=FontWeight.Black, color=MaterialTheme.colorScheme.primary)
                        Text("Native Beauty Studio", fontSize=13.sp, color=MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick={dark=!dark}) { Text(if (dark) "☀ Light" else "☾ Dark") }
                }
                if (original == null) {
                    Box(Modifier.fillMaxWidth().height(360.dp).background(MaterialTheme.colorScheme.surface, RoundedCornerShape(28.dp)).clickable { picker.launch("image/*") }, contentAlignment=Alignment.Center) {
                        Column(horizontalAlignment=Alignment.Center, verticalArrangement=Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Rounded.AddPhotoAlternate, null, tint=MaterialTheme.colorScheme.primary, modifier=Modifier.size(56.dp))
                            Text("Open a photo", fontSize=20.sp, fontWeight=FontWeight.Bold)
                            Text("Choose a picture to start editing", color=MaterialTheme.colorScheme.onSurfaceVariant)
                            Button(onClick={picker.launch("image/*")}) { Text("Select image") }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Beauty tools", fontWeight=FontWeight.Bold, fontSize=18.sp)
                    Text("Open a photo to use the native adjustment controls.", color=MaterialTheme.colorScheme.onSurfaceVariant, fontSize=13.sp)
                } else {
                    Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
                        Text("Photo Editor", fontWeight=FontWeight.Bold, modifier=Modifier.weight(1f))
                        TextButton(onClick={original=null;previewBitmap?.recycle();previewBitmap=null;resetAdjustments()}) { Text("Change photo") }
                    }
                    Box(Modifier.fillMaxWidth().height(360.dp).background(MaterialTheme.colorScheme.surface, RoundedCornerShape(24.dp)), contentAlignment=Alignment.Center) {
                        Image(bitmap=(previewBitmap ?: original!!).asImageBitmap(), contentDescription="Edited image preview", contentScale=ContentScale.Fit, modifier=Modifier.fillMaxSize().padding(8.dp))
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text("Beauty & Color", fontWeight=FontWeight.Bold, fontSize=18.sp, modifier=Modifier.weight(1f))
                        Icon(Icons.Rounded.Tune, null, tint=MaterialTheme.colorScheme.primary)
                    }
                    val sections = listOf("Basic", "Light", "Color", "Details", "Effects")
                    Row(horizontalArrangement=Arrangement.spacedBy(6.dp), modifier=Modifier.fillMaxWidth()) {
                        sections.forEach { section ->
                            FilterChip(selected=activeSection==section, onClick={activeSection=section}, label={Text(section, fontSize=11.sp)}, modifier=Modifier.weight(1f))
                        }
                    }
                    when(activeSection) {
                        "Basic" -> {
                            AdjustmentSlider("Brightness",brightness,-1f,1f,{brightness=it},{"${(it*100).toInt()}"})
                            AdjustmentSlider("Contrast",contrast,0.5f,1.8f,{contrast=it},{"${(it*100).toInt()}%"})
                            AdjustmentSlider("Saturation",saturation,0f,2f,{saturation=it},{"${(it*100).toInt()}%"})
                            AdjustmentSlider("Warmth",warmth,-1f,1f,{warmth=it},{"${(it*100).toInt()}"})
                        }
                        "Light" -> {
                            AdjustmentSlider("Highlights",highlights,-1f,1f,{highlights=it},{"${(it*100).toInt()}"})
                            AdjustmentSlider("Shadows",shadows,-1f,1f,{shadows=it},{"${(it*100).toInt()}"})
                            AdjustmentSlider("Fade",fade,0f,1f,{fade=it},{"${(it*100).toInt()}"})
                        }
                        "Color" -> {
                            AdjustmentSlider("Vibrance",vibrance,-1f,1f,{vibrance=it},{"${(it*100).toInt()}"})
                            AdjustmentSlider("Tint (Green ↔ Magenta)",tint,-1f,1f,{tint=it},{"${(it*100).toInt()}"})
                        }
                        "Details" -> AdjustmentSlider("Sharpness",sharpness,0f,1f,{sharpness=it},{"${(it*100).toInt()}"})
                        "Effects" -> {
                            AdjustmentSlider("Vignette",vignette,0f,1f,{vignette=it},{"${(it*100).toInt()}"})
                            AdjustmentSlider("Film grain",grain,0f,1f,{grain=it},{"${(it*100).toInt()}"})
                            Text("Grain and vignette are applied during export. Preview support is limited in this build.", color=MaterialTheme.colorScheme.onSurfaceVariant, fontSize=12.sp)
                        }
                    }
                    Text("Face Beauty", fontWeight=FontWeight.Bold, fontSize=18.sp, modifier=Modifier.padding(top=16.dp, bottom=6.dp))
                    Text(faceDetectionStatus, color=MaterialTheme.colorScheme.primary, fontSize=12.sp)
                    Text("Face-aware retouch uses detected face regions and eye landmarks. Detection runs on-device.", color=MaterialTheme.colorScheme.onSurfaceVariant, fontSize=12.sp)
                    AdjustmentSlider("Skin smoothing",skinSmooth,0f,1f,{skinSmooth=it},{"${(it*100).toInt()}%"})
                    AdjustmentSlider("Blemish reduction",blemishReduce,0f,1f,{blemishReduce=it},{"${(it*100).toInt()}%"})
                    AdjustmentSlider("Teeth whitening",teethWhiten,0f,1f,{teethWhiten=it},{"${(it*100).toInt()}%"})
                    AdjustmentSlider("Eye brightening",eyeBrighten,0f,1f,{eyeBrighten=it},{"${(it*100).toInt()}%"})
                    AdjustmentSlider("Nose narrowing (centered photo)",noseNarrow,0f,1f,{noseNarrow=it},{"${(it*100).toInt()}%"})
                    AdjustmentSlider("Jaw slimming (centered photo)",jawSlim,0f,1f,{jawSlim=it},{"${(it*100).toInt()}%"})
                    AdjustmentSlider("Eye enlargement",eyeEnlarge,0f,1f,{eyeEnlarge=it},{"${(it*100).toInt()}%"})
                    AdjustmentSlider("Lip color intensity",lipColor,0f,1f,{lipColor=it},{"${(it*100).toInt()}%"})
                    AdjustmentSlider("Lashes & eyebrows enhancement",lashBrow,0f,1f,{lashBrow=it},{"${(it*100).toInt()}%"})
                    AdjustmentSlider("Blush",blush,0f,1f,{blush=it},{"${(it*100).toInt()}%"})
                    AdjustmentSlider("Contour",contour,0f,1f,{contour=it},{"${(it*100).toInt()}%"})
                    AdjustmentSlider("Body reshape (basic center warp)",bodySlim,0f,1f,{bodySlim=it},{"${(it*100).toInt()}%"})
                    Text("Background replacement", fontWeight=FontWeight.Bold, modifier=Modifier.padding(top=10.dp))
                    Row(horizontalArrangement=Arrangement.spacedBy(6.dp), modifier=Modifier.fillMaxWidth()) { listOf("Original","Blue","Pink","Green","Black","White").forEach { p -> FilterChip(selected=bgPreset==p,onClick={bgPreset=p},label={Text(p,fontSize=11.sp)}) } }
                    Text("Background presets use a color-distance heuristic; clean subject cutouts are not guaranteed without segmentation.", color=MaterialTheme.colorScheme.onSurfaceVariant, fontSize=11.sp)
                    Text("Stickers", fontWeight=FontWeight.Bold, modifier=Modifier.padding(top=10.dp))
                    Row(horizontalArrangement=Arrangement.spacedBy(6.dp), modifier=Modifier.fillMaxWidth()) { listOf("None","♥","✨","★","🌸","👑").forEach { st -> FilterChip(selected=stickerPreset==st,onClick={stickerPreset=st},label={Text(st)}) } }
                    if (stickerPreset != "None") {
                        AdjustmentSlider("Sticker horizontal position", stickerX, 0.05f, 0.95f, { stickerX=it }, { "${(it*100).toInt()}%" })
                        AdjustmentSlider("Sticker vertical position", stickerY, 0.05f, 0.95f, { stickerY=it }, { "${(it*100).toInt()}%" })
                    }
                    Text("Beauty effects", fontWeight=FontWeight.Bold, modifier=Modifier.padding(top=10.dp))
                    Row(horizontalArrangement=Arrangement.spacedBy(6.dp), modifier=Modifier.fillMaxWidth()) { listOf("None","Soft","Glow","Vintage","Cool").forEach { ef -> FilterChip(selected=beautyEffect==ef,onClick={beautyEffect=ef},label={Text(ef,fontSize=11.sp)}) } }
                    Text("These are lightweight conventional effects; face/body segmentation and precise sticker placement require future models/tools.", color=MaterialTheme.colorScheme.onSurfaceVariant, fontSize=11.sp)
                    Text("Quick Looks", fontWeight=FontWeight.Bold, modifier=Modifier.padding(top=12.dp, bottom=8.dp))
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp), modifier=Modifier.fillMaxWidth()) {
                        QuickPreset("Natural",Modifier.weight(1f)){resetAdjustments()}
                        QuickPreset("Warm",Modifier.weight(1f)){resetAdjustments();warmth=.28f;saturation=1.08f;contrast=1.05f}
                        QuickPreset("Soft",Modifier.weight(1f)){resetAdjustments();contrast=.92f;saturation=.92f;fade=.12f;brightness=.04f}
                        QuickPreset("Vivid",Modifier.weight(1f)){resetAdjustments();saturation=1.35f;contrast=1.12f;vibrance=.25f}
                    }
                    Row(Modifier.fillMaxWidth().padding(top=8.dp), horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick={resetAdjustments()}, modifier=Modifier.weight(1f)) { Text("Reset all") }
                        Button(onClick={original?.let { saveProcessed(context,it,ProcessingSettings(brightness,contrast,saturation,warmth,highlights,shadows,vibrance,tint,fade,vignette,sharpness,grain,skinSmooth,blemishReduce,teethWhiten,eyeBrighten,noseNarrow,jawSlim,eyeEnlarge,lipColor,lashBrow,blush,contour,bodySlim,bgPreset,stickerPreset,beautyEffect,faceRegions,stickerX,stickerY)) }}, modifier=Modifier.weight(1f)) {
                            Icon(Icons.Rounded.SaveAlt,null); Spacer(Modifier.width(6.dp)); Text("Save photo")
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}


@Composable
private fun QuickPreset(name:String, modifier:Modifier=Modifier, apply:()->Unit) {
    OutlinedButton(onClick=apply, modifier=modifier, contentPadding=PaddingValues(horizontal=5.dp, vertical=9.dp)) { Text(name, fontSize=11.sp) }
}

@Composable
private fun AdjustmentSlider(label:String, value:Float, min:Float, max:Float, onChange:(Float)->Unit, display:(Float)->String) {
    Column(Modifier.fillMaxWidth().padding(vertical=4.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically) { Text(label, modifier=Modifier.weight(1f), fontSize=13.sp); Text(display(value), color=MaterialTheme.colorScheme.primary, fontSize=12.sp) }
        Slider(value=value, onValueChange=onChange, valueRange=min..max)
    }
}
private data class ProcessingSettings(
    val brightness:Float, val contrast:Float, val saturation:Float, val warmth:Float,
    val highlights:Float, val shadows:Float, val vibrance:Float, val tint:Float,
    val fade:Float, val vignette:Float, val sharpness:Float, val grain:Float,
    val skinSmooth:Float, val blemishReduce:Float, val teethWhiten:Float, val eyeBrighten:Float, val noseNarrow:Float, val jawSlim:Float, val eyeEnlarge:Float, val lipColor:Float, val lashBrow:Float, val blush:Float, val contour:Float, val bodySlim:Float, val bgPreset:String, val stickerPreset:String, val beautyEffect:String, val faces:List<FaceRegion>, val stickerX:Float, val stickerY:Float
)
private data class FaceRegion(val left:Float,val top:Float,val right:Float,val bottom:Float,val leftEyeX:Float?,val leftEyeY:Float?,val rightEyeX:Float?,val rightEyeY:Float?,val mouthX:Float?,val mouthY:Float?)
private fun detectFaceRegions(bitmap:Bitmap, callback:(List<FaceRegion>,String)->Unit) {
    val options=FaceDetectorOptions.Builder().setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE).setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL).setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE).setMinFaceSize(0.08f).build()
    val detector=FaceDetection.getClient(options)
    detector.process(InputImage.fromBitmap(bitmap,0)).addOnSuccessListener { faces ->
        val mapped=faces.map { face ->
            val b=face.boundingBox
            fun point(type:Int):android.graphics.PointF?=face.getLandmark(type)?.position
            val le=point(com.google.mlkit.vision.face.FaceLandmark.LEFT_EYE); val re=point(com.google.mlkit.vision.face.FaceLandmark.RIGHT_EYE); val mouth=point(com.google.mlkit.vision.face.FaceLandmark.MOUTH_BOTTOM)
            FaceRegion(b.left.toFloat(),b.top.toFloat(),b.right.toFloat(),b.bottom.toFloat(),le?.x,le?.y,re?.x,re?.y,mouth?.x,mouth?.y)
        }
        callback(mapped,if(mapped.isEmpty()) "No face detected — face tools are limited" else "Detected ${mapped.size} face(s) • on-device detection")
    }.addOnFailureListener { callback(emptyList(),"Face detection failed: ${it.localizedMessage ?: "unknown error"}") }.addOnCompleteListener { detector.close() }
}
private fun decodeBitmapScaled(stream:InputStream):Bitmap {
    val bytes=stream.readBytes(); val opts=BitmapFactory.Options().apply { inJustDecodeBounds=true }
    BitmapFactory.decodeByteArray(bytes,0,bytes.size,opts); var sample=1; val maxDim=2400
    while(opts.outWidth/sample>maxDim || opts.outHeight/sample>maxDim) sample*=2
    return BitmapFactory.decodeByteArray(bytes,0,bytes.size,BitmapFactory.Options().apply { inSampleSize=sample.coerceAtLeast(1) }) ?: throw IllegalArgumentException("Image decode failed")
}
private fun saveProcessed(context:android.content.Context, source:Bitmap, s:ProcessingSettings) {
    try {
        val out=processBitmap(source,s)
        val values=ContentValues().apply { put(MediaStore.Images.Media.DISPLAY_NAME,"Elify_${System.currentTimeMillis()}.jpg");put(MediaStore.Images.Media.MIME_TYPE,"image/jpeg");put(MediaStore.Images.Media.RELATIVE_PATH,"Pictures/Elify") }
        val uri=context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,values) ?: throw Exception("Storage insert failed")
        context.contentResolver.openOutputStream(uri)?.use { out.compress(Bitmap.CompressFormat.JPEG,95,it) }
        Toast.makeText(context,"Saved to Pictures/Elify",Toast.LENGTH_LONG).show()
        if(out!==source) out.recycle()
    } catch(e:Exception) { Toast.makeText(context,"Save failed: ${e.message}",Toast.LENGTH_LONG).show() }
}
private fun boxBlurPixels(src: IntArray, w: Int, h: Int, radius: Int): IntArray {
    if (radius <= 0) return src.copyOf()
    val out = IntArray(src.size)
    for (y in 0 until h) for (x in 0 until w) {
        var rr=0; var gg=0; var bb=0; var count=0
        for (yy in max(0,y-radius)..min(h-1,y+radius)) for (xx in max(0,x-radius)..min(w-1,x+radius)) {
            val c=src[yy*w+xx]; rr+=Color.red(c); gg+=Color.green(c); bb+=Color.blue(c); count++
        }
        val i=y*w+x; out[i]=Color.rgb(rr/count,gg/count,bb/count)
    }
    return out
}
private fun mix(a:Float,b:Float,t:Float)=a+(b-a)*t.coerceIn(0f,1f)

private fun processBitmap(src:Bitmap,s:ProcessingSettings):Bitmap {
    val w=src.width; val h=src.height; val out=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888)
    val pixels=IntArray(w*h); src.getPixels(pixels,0,w,0,0,w,h)
    val smoothBlur=if(s.skinSmooth>0f || s.blemishReduce>0f) boxBlurPixels(pixels,w,h,2) else pixels
    val amount=s.brightness*255f+s.fade*18f; val c=s.contrast; val sat=s.saturation; val warm=s.warmth*30f; val mag=s.tint*22f
    val rnd=Random(113)
    for(y in 0 until h) for(x in 0 until w) {
        val idx=y*w+x
        // Subtle center-focused horizontal warp: face is assumed near image center.
        val yn=y.toFloat()/h
        var sourceX=x.toFloat()
        // Eye enlargement: local radial inverse warp around detected eye landmarks, with smooth falloff.
        if (s.eyeEnlarge > 0f) {
            val eyeFaces = s.faces.filter { it.leftEyeX != null && it.rightEyeX != null }
            for (f in eyeFaces) {
                val eyeRadius = (f.right-f.left)*0.12f
                for (ex in listOf(f.leftEyeX, f.rightEyeX)) {
                    val ey = if (ex == f.leftEyeX) f.leftEyeY else f.rightEyeY
                    if (ex != null && ey != null) {
                        val dx = sourceX-ex; val dy = y-ey; val dist = kotlin.math.hypot(dx,dy)
                        if (dist < eyeRadius) {
                            val falloff = (1f-dist/eyeRadius).coerceIn(0f,1f)
                            val displacement = s.eyeEnlarge*0.22f*falloff
                            sourceX = ex + dx*(1f-displacement)
                        }
                    }
                }
            }
        }
        if (s.noseNarrow>0f && yn in 0.38f..0.62f) {
            val band=((yn-0.38f)/0.24f).let { (1f- kotlin.math.abs(it-0.5f)*2f).coerceIn(0f,1f) }
            val face=s.faces.firstOrNull { x.toFloat() in it.left..it.right && y.toFloat() in it.top..it.bottom }
            val center=face?.let { (it.left+it.right)*0.5f } ?: w*0.5f; val faceWidth=face?.let { it.right-it.left } ?: w*0.32f; val rel=(x-center)/(faceWidth*0.16f)
            sourceX-= rel* s.noseNarrow*3.5f*band
        }
        if (s.jawSlim>0f && yn in 0.62f..0.90f) {
            val band=((yn-0.62f)/0.28f).let { kotlin.math.sin(it*3.1415926f).coerceIn(0f,1f) }
            val face=s.faces.firstOrNull { x.toFloat() in it.left..it.right && y.toFloat() in it.top..it.bottom }
            val center=face?.let { (it.left+it.right)*0.5f } ?: w*0.5f; val faceWidth=face?.let { it.right-it.left } ?: w*0.64f; val rel=(x-center)/(faceWidth*0.32f)
            sourceX-= rel*s.jawSlim*5f*band
        }
        if (s.bodySlim > 0f && yn in 0.48f..0.98f) {
            val bodyCenter = s.faces.firstOrNull()?.let { (it.left+it.right)*0.5f } ?: w*0.5f
            // Smooth localized waist-to-hip warp. Strength tapers at both ends to reduce visible seams.
            val t=((yn-0.48f)/0.50f).coerceIn(0f,1f)
            val taper=kotlin.math.sin(t*3.1415926f).pow(2)
            val influence=(1f-kotlin.math.abs((x-bodyCenter)/(w*0.42f)).coerceIn(0f,1f)).coerceIn(0f,1f)
            val bodyScale=(1f-s.bodySlim*0.14f*taper*influence).coerceAtLeast(0.86f)
            sourceX=bodyCenter+(sourceX-bodyCenter)/bodyScale
        }
        val sx=sourceX.toInt().coerceIn(0,w-1); val color=pixels[y*w+sx]; val a=Color.alpha(color)
        var r=Color.red(color).toFloat(); var g=Color.green(color).toFloat(); var b=Color.blue(color).toFloat()
        val blurred=smoothBlur[idx]
        val skinColorLike=(r>65f && r>g*0.92f && r> b*1.05f && (r-b)>12f)
        val face= s.faces.firstOrNull { x.toFloat() in it.left..it.right && y.toFloat() in it.top..it.bottom }
        val skinLike=skinColorLike && face!=null
        val inFace=face!=null
        val smoothAmount=(s.skinSmooth*0.62f + s.blemishReduce*0.35f).coerceIn(0f,0.72f)
        if (skinLike && smoothAmount>0f) { r=mix(r,Color.red(blurred).toFloat(),smoothAmount); g=mix(g,Color.green(blurred).toFloat(),smoothAmount); b=mix(b,Color.blue(blurred).toFloat(),smoothAmount) }
        // Brighten neutral, light pixels heuristically for eye whites/teeth; no face segmentation in this build.
        val luminance=(0.299f*r+0.587f*g+0.114f*b)
        val neutral=(max(r,max(g,b))-min(r,min(g,b)))<48f
        if (neutral && luminance>105f && inFace) {
            val mouthRadius=max(w,h)*0.035f
            val mouthMask=face?.mouthX?.let { mx -> face.mouthY?.let { my -> if(kotlin.math.hypot(x-mx,y-my)<mouthRadius && r>g*0.90f && g>b*1.02f && luminance>115f) 1f else 0f } } ?: 0f
            val eyeRadius=max(w,h)*0.018f
            fun nearEye(ex:Float?,ey:Float?):Float=if(ex!=null && ey!=null && kotlin.math.hypot(x-ex,y-ey)<eyeRadius && luminance>125f) 1f else 0f
            val eyeMask=max(nearEye(face?.leftEyeX,face?.leftEyeY),nearEye(face?.rightEyeX,face?.rightEyeY))
            val toothLift=s.teethWhiten*mouthMask*24f; val eyeLift=s.eyeBrighten*eyeMask*18f
            r+=toothLift+eyeLift; g+=toothLift+eyeLift; b+=toothLift*0.65f+eyeLift
        }
        val lum=(0.299f*r+0.587f*g+0.114f*b)/255f
        val shadowWeight=(1f-lum).pow(2); val highlightWeight=lum.pow(2)
        r+=s.shadows*65f*shadowWeight+s.highlights*65f*highlightWeight
        g+=s.shadows*65f*shadowWeight+s.highlights*65f*highlightWeight
        b+=s.shadows*65f*shadowWeight+s.highlights*65f*highlightWeight
        r=(r-128f)*c+128f+amount+warm+mag
        g=(g-128f)*c+128f+amount-mag*.35f
        b=(b-128f)*c+128f+amount-warm-mag
        val gray=0.299f*r+0.587f*g+0.114f*b
        val satAdj=sat+(s.vibrance*(1f-lum).coerceIn(0f,1f)*0.65f)
        r=gray+(r-gray)*satAdj; g=gray+(g-gray)*satAdj; b=gray+(b-gray)*satAdj
        if(s.fade>0f){val f=s.fade*22f;r=r*(1f-s.fade)+f;g=g*(1f-s.fade)+f;b=b*(1f-s.fade)+f}
        if(s.vignette>0f){val nx=(x-w/2f)/(w/2f);val ny=(y-h/2f)/(h/2f);val radial=(nx*nx+ny*ny).coerceAtMost(1.4f);val factor=1f-s.vignette*0.42f*radial;r*=factor;g*=factor;b*=factor}
        if(s.grain>0f){val n=(rnd.nextFloat()-0.5f)*s.grain*28f;r+=n;g+=n;b+=n}
        pixels[idx]=Color.argb(a,r.toInt().coerceIn(0,255),g.toInt().coerceIn(0,255),b.toInt().coerceIn(0,255))
    }
    // Approximate makeup overlays around detected facial landmarks; deliberately subtle.
    for (face in s.faces) {
        val fw=(face.right-face.left).coerceAtLeast(1f); val fh=(face.bottom-face.top).coerceAtLeast(1f)
        val cx=(face.left+face.right)/2f
        val mouthX=face.mouthX ?: cx; val mouthY=face.mouthY ?: (face.top+fh*0.72f)
        val lipRx=fw*0.105f; val lipRy=fh*0.035f
        val eyePoints=listOf(face.leftEyeX to face.leftEyeY, face.rightEyeX to face.rightEyeY)
        val cheekCenters=listOf(face.left+fw*0.25f to face.top+fh*0.66f, face.left+fw*0.75f to face.top+fh*0.66f)
        for (y in max(0,face.top.toInt()) until min(h,face.bottom.toInt())) for (x in max(0,face.left.toInt()) until min(w,face.right.toInt())) {
            val idx=y*w+x; val c=pixels[idx]; var rr=Color.red(c).toFloat(); var gg=Color.green(c).toFloat(); var bb=Color.blue(c).toFloat()
            val lipDist=((x-mouthX)/lipRx).pow(2)+((y-mouthY)/lipRy).pow(2)
            if(s.lipColor>0f && lipDist<1f){val alpha=(s.lipColor*(1f-lipDist)*0.26f);rr=mix(rr,205f,alpha);gg=mix(gg,55f,alpha);bb=mix(bb,95f,alpha)}
            for ((ex,ey) in eyePoints) if(ex!=null&&ey!=null){val d=kotlin.math.hypot(x-ex,y-ey);if(s.lashBrow>0f&&d<fw*0.11f){val a=s.lashBrow*0.14f;rr=mix(rr,35f,a);gg=mix(gg,20f,a);bb=mix(bb,28f,a)};}
            for ((ccx,ccy) in cheekCenters){val d=((x-ccx)/(fw*0.12f)).pow(2)+((y-ccy)/(fh*0.065f)).pow(2);if(s.blush>0f&&d<1f){val a=s.blush*(1f-d)*0.13f;rr=mix(rr,225f,a);gg=mix(gg,95f,a);bb=mix(bb,125f,a)};if(s.contour>0f){val cd=((x-ccx)/(fw*0.18f)).pow(2)+((y-(ccy+fh*0.04f))/(fh*0.08f)).pow(2);if(cd<1f){val a=s.contour*(1f-cd)*0.08f;rr*=1f-a;gg*=1f-a;bb*=1f-a}}}
            pixels[idx]=Color.rgb(rr.toInt().coerceIn(0,255),gg.toInt().coerceIn(0,255),bb.toInt().coerceIn(0,255))
        }
    }
    // Background replacement: edge-seeded color similarity flood fill. Face bounding boxes are protected.
    if (s.bgPreset != "Original") {
        val bgColor = when (s.bgPreset) { "Blue" -> Color.rgb(95,155,235); "Pink" -> Color.rgb(235,145,185); "Green" -> Color.rgb(100,190,135); "Black" -> Color.BLACK; else -> Color.WHITE }
        val mask=BooleanArray(w*h); val queue=IntArray(w*h); var head=0; var tail=0
        val seeds=listOf(0,w-1,(h-1)*w,h*w-1)
        fun isFacePixel(index:Int):Boolean { val sx=index%w; val sy=index/w; return s.faces.any { sx.toFloat() in it.left..it.right && sy.toFloat() in it.top..it.bottom } }
        for(seed in seeds) if(!mask[seed] && !isFacePixel(seed)) { mask[seed]=true; queue[tail++]=seed }
        val threshold=100
        while(head<tail) {
            val index=queue[head++]; val x=index%w; val y=index/w; val base=pixels[index]
            val neighbors=intArrayOf(if(x>0) index-1 else -1,if(x<w-1) index+1 else -1,if(y>0) index-w else -1,if(y<h-1) index+w else -1)
            for(n in neighbors) if(n>=0 && !mask[n]) {
                val nx=n%w; val ny=n/w
                val protected=s.faces.any { nx.toFloat() in it.left..it.right && ny.toFloat() in it.top..it.bottom }
                val c=pixels[n]
                val dist=kotlin.math.abs(Color.red(c)-Color.red(base))+kotlin.math.abs(Color.green(c)-Color.green(base))+kotlin.math.abs(Color.blue(c)-Color.blue(base))
                if(!protected && dist<threshold) { mask[n]=true; queue[tail++]=n }
            }
        }
        for(i in pixels.indices) if(mask[i]) { val pc=pixels[i]; pixels[i]=Color.rgb(mix(Color.red(pc).toFloat(),Color.red(bgColor).toFloat(),0.92f).toInt(),mix(Color.green(pc).toFloat(),Color.green(bgColor).toFloat(),0.92f).toInt(),mix(Color.blue(pc).toFloat(),Color.blue(bgColor).toFloat(),0.92f).toInt()) }
    }
    // Whole-image effect presets, implemented without AI.
    if(s.beautyEffect!="None") for(i in pixels.indices){val pc=pixels[i];val r=Color.red(pc).toFloat();val g=Color.green(pc).toFloat();val b=Color.blue(pc).toFloat();pixels[i]=when(s.beautyEffect){"Soft"->Color.rgb((r*0.96f+12).toInt().coerceIn(0,255),(g*0.96f+12).toInt().coerceIn(0,255),(b*0.96f+12).toInt().coerceIn(0,255));"Glow"->Color.rgb((r*1.04f+5).toInt().coerceIn(0,255),(g*1.04f+5).toInt().coerceIn(0,255),(b*1.04f+5).toInt().coerceIn(0,255));"Vintage"->Color.rgb((r*0.92f+18).toInt().coerceIn(0,255),(g*0.92f+8).toInt().coerceIn(0,255),(b*0.82f+4).toInt().coerceIn(0,255));"Cool"->Color.rgb((r*0.98f).toInt().coerceIn(0,255),(g*0.98f).toInt().coerceIn(0,255),(b*1.08f).toInt().coerceIn(0,255));else->pc}}
    out.setPixels(pixels,0,w,0,0,w,h)
    if(s.sharpness>0.01f) applySimpleSharpen(out,s.sharpness)
    if(s.stickerPreset!="None") { val canvas=Canvas(out); val paint=Paint(Paint.ANTI_ALIAS_FLAG).apply{ textSize=(min(w,h)*0.12f).coerceAtLeast(42f); color=Color.WHITE; setShadowLayer(8f,2f,2f,Color.BLACK)}; canvas.drawText(s.stickerPreset,w*s.stickerX,h*s.stickerY,paint) }
    return out
}
private fun applySimpleSharpen(bitmap:Bitmap, amount:Float) {
    val w=bitmap.width; val h=bitmap.height; if(w<3||h<3)return
    val src=IntArray(w*h); bitmap.getPixels(src,0,w,0,0,w,h); val dst=src.copyOf(); val strength=amount*0.45f
    for(y in 1 until h-1) for(x in 1 until w-1) {
        val i=y*w+x; val center=src[i]
        for(channel in 0..2) {
            val c=when(channel){0->Color.red(center);1->Color.green(center);else->Color.blue(center)}
            val n=when(channel){0->Color.red(src[i-w])+Color.red(src[i+w])+Color.red(src[i-1])+Color.red(src[i+1]);1->Color.green(src[i-w])+Color.green(src[i+w])+Color.green(src[i-1])+Color.green(src[i+1]);else->Color.blue(src[i-w])+Color.blue(src[i+w])+Color.blue(src[i-1])+Color.blue(src[i+1])}
            val v=(c+(c*4-n)*strength).toInt().coerceIn(0,255)
            dst[i]=when(channel){0->Color.rgb(v,Color.green(dst[i]),Color.blue(dst[i]));1->Color.rgb(Color.red(dst[i]),v,Color.blue(dst[i]));else->Color.rgb(Color.red(dst[i]),Color.green(dst[i]),v)}
        }
    }
    bitmap.setPixels(dst,0,w,0,0,w,h)
}
