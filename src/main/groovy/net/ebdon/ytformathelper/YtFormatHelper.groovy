package net.ebdon.ytformathelper

import groovy.transform.TypeChecked
import org.apache.logging.log4j.Level

/**
 * @file
 * @author      Terry Ebdon
 * @date        December 2026
 * @copyright   Terry Ebdon, 2026
 * Find required YouTube audio and video formats for given YouTube urls.
 */
 @groovy.util.logging.Log4j2
 class YtFormatHelper {
  final String whiteSpace   = /\s+/
  final String audioRegex   = /.*\[en.*].*/
  final String videoRegex   = /.*video only\s+720p.*/
  List<String> audioFormats = []
  List<String> videoFormats = []
  Integer urlNum = 0

  static void main(String[] args) {
    new YtFormatHelper().run()
  }

  void run() {
    BufferedReader br = new BufferedReader(new InputStreamReader(System.in))
    log.info 'Parsing results...'

    String line = ''
    while ( line != null ) {
      line = br.readLine()
      log.debug "## $line"
      if (line != null ) {
        if (errorIn(line)) {
          return
        }

        if (line.startsWith '[info] Available formats for') {
          log.info line
        }
        if (line.split(/\s/).first() == 'ID') {
          if (urlNum > 0) {
            report()
            reset()
          }
          ++urlNum
          log.debug "Checking formats for URL No. $urlNum"
        }
        if (line.contains('audio only')) {
          processAudioFormat()
        }
        if (line.contains('video only')) {
          processVideoFormat line
        }
      }
    }
    report()
  }

  @TypeChecked
  final Boolean errorIn( final String line) {
    if (line.startsWith 'ERROR') {
      log.error line
      log.fatal '!!! ABORTING !!!'
      true
    } else {
      false
    }
  }

  @TypeChecked
  final void processAudioFormat(final String line) {
    log.debug 'Processing audio format'
    log.debug ">> ! $line"
    if (line ==~ audioRegex) {
      audioFormats << line
    } else {
      log.debug ">> x $line"
    }
  }

  @TypeChecked
  final void processVideoFormat(final String line) {
    log.debug 'Processing video format'
    if (line ==~ videoRegex) {
      videoFormats << line
    }
  }

  @TypeChecked
  final void report() {
    reportFormatsFound()
    String avArgument = ''
    if (audioFormats.size()) {
      final String targetAudioFormat = audioFormats.last()
      avArgument = targetAudioFormat.split(whiteSpace).first()
      log.debug "Target audio argument: $avArgument"

      if (videoFormats.size()) {
        final String targetVideoFormat = videoFormats.first()
        final String videoArg = targetVideoFormat.split(whiteSpace).first()
        log.debug "Target video argument: $videoArg"
        avArgument += "+$videoArg"
      } else {
        log.warn 'Video format not found'
      }
      log.printf Level.INFO, 'Video %3d: -f%s%n', urlNum, avArgument
    }
  }

  @TypeChecked
  final void reportFormatsFound() {
    final String divider = '=' * 79
    log.with {
      debug "${audioFormats.size()} EN formats found"
      debug audioFormats.join(System.lineSeparator())
      debug divider
      debug "${videoFormats.size()} video formats found"
      debug videoFormats.join(System.lineSeparator())
      debug divider
    }
  }
  @TypeChecked
  void reset() {
    audioFormats = []
    videoFormats = []
  }
}
