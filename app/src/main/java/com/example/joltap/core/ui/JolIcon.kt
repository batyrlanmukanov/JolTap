package com.example.joltap.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

enum class JolGlyph { Home, Map, Trophy, Person, Compass, Mountain, Food, Camera, Close, Plus, Check, Search, Cloud, Flag }

@Composable fun JolIcon(glyph: JolGlyph, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurface) {
 Canvas(modifier.size(24.dp)) {
  val unit=size.minDimension/24f
  fun point(x:Float,y:Float)=Offset(x*unit,y*unit)
  fun line(x:Float,y:Float,xx:Float,yy:Float)=drawLine(color,point(x,y),point(xx,yy),1.7f*unit,StrokeCap.Round)
  fun path(vararg pairs:Pair<Float,Float>,close:Boolean=false) {
   drawPath(Path().apply {pairs.forEachIndexed {i,(x,y)->if(i==0)moveTo(x*unit,y*unit)else lineTo(x*unit,y*unit)};if(close)close()},color,style=Stroke(1.7f*unit,cap=StrokeCap.Round))
  }
  when(glyph) {
   JolGlyph.Home -> {path(3f to 10f,12f to 3f,21f to 10f);path(5f to 9f,5f to 21f,19f to 21f,19f to 9f);path(9f to 21f,9f to 14f,15f to 14f,15f to 21f)}
   JolGlyph.Map -> {path(3f to 5f,9f to 3f,15f to 5f,21f to 3f,21f to 19f,15f to 21f,9f to 19f,3f to 21f,close=true);line(9f,3f,9f,19f);line(15f,5f,15f,21f)}
   JolGlyph.Trophy -> {path(7f to 3f,17f to 3f,17f to 10f,15f to 14f,9f to 14f,7f to 10f,close=true);path(7f to 5f,3f to 5f,3f to 9f,7f to 11f);path(17f to 5f,21f to 5f,21f to 9f,17f to 11f);line(12f,14f,12f,20f);line(7f,21f,17f,21f)}
   JolGlyph.Person -> {drawCircle(color,4f*unit,point(12f,7f),style=Stroke(1.7f*unit));drawArc(color,180f,180f,false,point(4f,14f),Size(16f*unit,14f*unit),style=Stroke(1.7f*unit))}
   JolGlyph.Compass -> {drawCircle(color,9f*unit,point(12f,12f),style=Stroke(1.7f*unit));path(15.5f to 8.5f,13.5f to 13.5f,8.5f to 15.5f,10.5f to 10.5f,close=true)}
   JolGlyph.Mountain -> {path(2f to 20f,9f to 5f,14f to 15f,17f to 9f,23f to 20f,close=true);path(7f to 9f,9f to 12f,11f to 9f)}
   JolGlyph.Food -> {line(6f,3f,6f,21f);line(3f,3f,3f,8f);line(9f,3f,9f,8f);path(3f to 8f,6f to 10f,9f to 8f);path(18f to 3f,15f to 10f,18f to 11f,18f to 21f);line(18f,3f,18f,11f)}
   JolGlyph.Camera -> {path(3f to 7f,8f to 7f,10f to 4f,15f to 4f,17f to 7f,21f to 7f,21f to 20f,3f to 20f,close=true);drawCircle(color,4f*unit,point(12f,13f),style=Stroke(1.7f*unit))}
   JolGlyph.Close -> {line(6f,6f,18f,18f);line(18f,6f,6f,18f)}
   JolGlyph.Plus -> {line(12f,4f,12f,20f);line(4f,12f,20f,12f)}
   JolGlyph.Check -> path(4f to 12f,9f to 17f,20f to 6f)
   JolGlyph.Search -> {drawCircle(color,6f*unit,point(10f,10f),style=Stroke(1.7f*unit));line(15f,15f,21f,21f)}
   JolGlyph.Cloud -> {drawOval(color,point(3f,9f),Size(18f*unit,10f*unit),style=Stroke(1.7f*unit));drawArc(color,180f,180f,false,point(7f,4f),Size(10f*unit,12f*unit),style=Stroke(1.7f*unit));line(3f,3f,21f,21f)}
   JolGlyph.Flag -> {line(5f,3f,5f,22f);path(5f to 4f,20f to 4f,16f to 9f,20f to 14f,5f to 14f)}
  }
 }
}
