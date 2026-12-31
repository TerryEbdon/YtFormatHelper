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
  String line = ''

  static void main(String[] args) {
    new YtFormatHelper().run()
  }

  void run() {
    BufferedReader br = new BufferedReader(new InputStreamReader(System.in))
    log.info 'Parsing results...'

    while ( line != null ) {
      line = br.readLine()
      processLine()
    }
    report()
  }

  void processLine() {
    log.debug "## $line"
    if (line != null ) {
      if (errorInLine()) {
        return
      }

      if (line.startsWith '[info] Available formats for') {
        log.info line
      }
      if (line.split(/\s/).first() == 'ID') {
        moveToNextUrl()
      }
      if (line.contains('audio only')) {
        processAudioFormat()
      }
      if (line.contains('video only')) {
        processVideoFormat()
      }
    }
  }

  @TypeChecked
  void moveToNextUrl() {
    if (urlNum > 0) {
      report()
      reset()
    }
    ++urlNum
    log.debug "Checking formats for URL No. $urlNum"
  }

  @TypeChecked
  final Boolean errorInLine() {
    if (line.startsWith 'ERROR') {
      log.error line
      log.fatal '!!! ABORTING !!!'
      true
    } else {
      false
    }
  }

  @TypeChecked
  final void processAudioFormat() {
    log.debug 'Processing audio format'
    log.debug ">> ! $line"
    if (line ==~ audioRegex) {
      audioFormats << line
    } else {
      log.debug ">> x $line"
    }
  }

  @TypeChecked
  final void processVideoFormat() {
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
      avArgument = grabAudioFormat()
      log.debug "Target audio argument: $avArgument"

      if (videoFormats.size()) {
        final String videoArg = grabVideoFormat()
        log.debug "Target video argument: $videoArg"
        avArgument += "+$videoArg"
      } else {
        warnVideoFormatNotFound()
      }
      log.printf Level.INFO, 'Video %3d: -f%s', urlNum, avArgument
    } else {
      warnAudioFormatNotFound()
    }
  }

  @TypeChecked
  final void warnAudioFormatNotFound() {
    log.warn 'Audio format not found'
  }

  @TypeChecked
  final void warnVideoFormatNotFound() {
    log.warn 'Video format not found'
  }

  @TypeChecked
  final String grabAudioFormat() {
    audioFormats.last().split(whiteSpace).first()
  }

  @TypeChecked
  final String grabVideoFormat() {
    videoFormats.first().split(whiteSpace).first()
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
