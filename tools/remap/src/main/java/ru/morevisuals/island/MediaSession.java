package ru.morevisuals.island;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

final class MediaSession {
   private static volatile MediaSession.@Nullable Data c;
   private static @Nullable Process a_recovered1;
   static volatile int e;
   private static final Logger a_recovered2 = LoggerFactory.getLogger("MoreVisuals/media");
   private static @Nullable Writer a_recovered3;
   private static volatile boolean bn;
   static volatile int fb;
   static volatile MediaSession.@Nullable Data a_recovered4;

   static synchronized void hc() {
      if (a_recovered1 == null && !bn && af()) {
         try {
            String text = Base64.getEncoder().encodeToString(d(ProcessHandle.current().pid()).getBytes(StandardCharsets.UTF_16LE));
            ProcessBuilder processBuilder = new ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-EncodedCommand", text);
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();
            a_recovered1 = process;
            OutputStream outputStream = process.getOutputStream();
            a_recovered3 = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);
            Thread thread = new Thread(() -> b(process), "MoreVisuals media sessions");
            thread.setDaemon(true);
            thread.start();
         } catch (Exception exception) {
            bn = true;
            a_recovered2.info("MoreVisuals: no media sessions ({})", exception.toString());
         }
      }
   }

   private static void b(Process process2) {
      try {
         String text2;
         try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(process2.getInputStream(), StandardCharsets.UTF_8))) {
            while ((text2 = bufferedReader.readLine()) != null) {
               if (text2.equals("N") || text2.equals("E") || text2.startsWith("T\t")) {
                  e++;
               }

               if (text2.startsWith("C\t")) {
                  String[] values = text2.split("\t", 3);
                  String[] values2 = (values.length > 1 ? values[1] : "").split("\\|", -1);
                  StringBuilder stringBuilder = new StringBuilder();

                  for (int index = 0; index < values2.length; index++) {
                     stringBuilder.append(index == 0 ? "" : "|").append(values2[index].strip());
                  }

                  AlbumCover.b(stringBuilder.toString(), values.length > 2 ? values[2].strip() : "");
               } else if (text2.startsWith("T\t")) {
                  String[] values3 = text2.split("\t", -1);
                  if (values3.length >= 7) {
                     c = new MediaSession.Data(
                        values3[1].strip(), values3[2].strip(), values3[3].strip(), "Playing".equals(values3[4]), f(values3[5]), f(values3[6]), System.nanoTime()
                     );
                  }
               } else if (text2.equals("N")) {
                  c = null;
               }
            }
         } catch (Exception exception2) {
         }
      } finally {
         synchronized (MediaSession.class) {
            if (a_recovered1 == process2) {
               a_recovered1 = null;
            }
         }
      }
   }

   private static String d(long time) {
      String text3 = "[Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager]";
      String text4 = "[Windows.Media.Control.GlobalSystemMediaTransportControlsSessionMediaProperties]";
      String text5 = "[Windows.Storage.Streams.IRandomAccessStreamWithContentType]";
      return "$ErrorActionPreference='Stop';$ProgressPreference='SilentlyContinue';[Console]::OutputEncoding=[Text.Encoding]::UTF8;Add-Type -AssemblyName System.Runtime.WindowsRuntime;$a=([System.WindowsRuntimeSystemExtensions].GetMethods()|?{$_.Name -eq 'AsTask' -and $_.GetParameters().Count -eq 1 -and $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1'})[0];function W($o,[Type]$t){$k=$a.MakeGenericMethod($t).Invoke($null,@($o));$null=$k.Wait(-1);$k.Result};$null=[Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager,Windows.Media.Control,ContentType=WindowsRuntime];$null=[Windows.Storage.Streams.IRandomAccessStreamWithContentType,Windows.Storage.Streams,ContentType=WindowsRuntime];$m=W ("
         + text3
         + "::RequestAsync()) ("
         + text3
         + ");function C($v){([string]$v) -replace '[\\t\\r\\n|]',' '};$sr=New-Object IO.StreamReader([Console]::OpenStandardInput(),[Text.Encoding]::UTF8);$rd=$sr.ReadLineAsync();$last='';$next=[DateTime]::MinValue;while($true){if($rd.IsCompleted){$cmd=$rd.Result;if($cmd -eq $null){exit};$rd=$sr.ReadLineAsync();try{$s=$m.GetCurrentSession();if($s){if($cmd -eq 'P'){$null=W ($s.TryTogglePlayPauseAsync()) ([bool])}elseif($cmd -eq 'N'){$null=W ($s.TrySkipNextAsync()) ([bool])}elseif($cmd -eq 'B'){$null=W ($s.TrySkipPreviousAsync()) ([bool])}elseif($cmd.StartsWith('S ')){$null=W ($s.TryChangePlaybackPositionAsync([long]([double]$cmd.Substring(2)*10000000))) ([bool])}}}catch{};$next=[DateTime]::Now.AddMilliseconds(150)};if([DateTime]::Now -ge $next){$next=[DateTime]::Now.AddMilliseconds(1000);if(-not (Get-Process -Id "
         + time
         + " -ErrorAction SilentlyContinue)){exit};try{$s=$m.GetCurrentSession();if($s){$p=W ($s.TryGetMediaPropertiesAsync()) ("
         + text4
         + ");$i=$s.GetPlaybackInfo();$l=$s.GetTimelineProperties();$key=(C $s.SourceAppUserModelId)+'|'+(C $p.Title)+'|'+(C $p.Artist);[Console]::Out.WriteLine('T'+\"`t\"+(C $s.SourceAppUserModelId)+\"`t\"+(C $p.Title)+\"`t\"+(C $p.Artist)+\"`t\"+$i.PlaybackStatus+\"`t\"+[int]$l.Position.TotalSeconds+\"`t\"+[int]$l.EndTime.TotalSeconds);if($key -ne $last){$last=$key;$b='';try{if($p.Thumbnail){$st=W ($p.Thumbnail.OpenReadAsync()) ("
         + text5
         + ");$ns=[System.IO.WindowsRuntimeStreamExtensions]::AsStreamForRead($st);$ms=New-Object IO.MemoryStream;$ns.CopyTo($ms);if($ms.Length -lt 3000000){$b=[Convert]::ToBase64String($ms.ToArray())};$ns.Dispose()}}catch{};[Console]::Out.WriteLine('C'+\"`t\"+$key+\"`t\"+$b)}}else{[Console]::Out.WriteLine('N');$last=''}}catch{[Console]::Out.WriteLine('E')};[Console]::Out.Flush()};Start-Sleep -Milliseconds 50}";
   }

   private static int f(String text6) {
      try {
         return Integer.parseInt(text6.strip());
      } catch (NumberFormatException numberFormatException) {
         return 0;
      }
   }

   static boolean x(String text7) {
      if (a_recovered4 != null) {
         fb++;
         return true;
      }

      Writer writer = a_recovered3;
      if (writer == null) {
         return false;
      }

      try {
         synchronized (MediaSession.class) {
            writer.write(text7);
            writer.write(10);
            writer.flush();
         }

         fb++;
         return true;
      } catch (IOException exception3) {
         return false;
      }
   }

   static MediaSession.@Nullable Data a() {
      MediaSession.Data data = a_recovered4;
      if (data != null) {
         return data;
      }

      MediaSession.Data data2 = c;
      return data2 != null && System.nanoTime() - data2.seenAt < 5000000000L ? data2 : null;
   }

   static synchronized void hl() {
      Process process3 = a_recovered1;
      a_recovered1 = null;
      c = null;
      a_recovered3 = null;
      if (process3 != null) {
         process3.destroy();
      }
   }

   private MediaSession() {
   }

   static boolean af() {
      return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).startsWith("windows");
   }

   record Data(String app, String title, String artist, boolean playing, int position, int length, long seenAt) {
      String bj() {
         return this.app + "|" + this.title + "|" + this.artist;
      }
   }
}
