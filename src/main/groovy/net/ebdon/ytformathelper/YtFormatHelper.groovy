package net.ebdon.ytformathelper

import groovy.transform.TypeChecked

/**
 * @file
 * @author      Terry Ebdon
 * @date        December 2026
 * @copyright   Terry Ebdon, 2026
 * Find required YouTube audio and video formats for given YouTube urls.
 */
 class YtFormatHelper {
  List<String> audioFormats = []
  List<String> videoFormats = []
  Integer urlNum = 0

  static void main(String[] args) {
    new YtFormatHelper().run()
  }

  void run() {
    BufferedReader br = new BufferedReader(new InputStreamReader(System.in))
    println 'Parsing results...'
    // return
    final String videoRegex = /.*video only\s+720p.*/

    String line = ''
    while ( line != null ) {
      line = br.readLine()
      // println "## $line"
      if (line != null ) {
        if (line.startsWith 'ERROR') {
          println line
          println '!!! ABORTING !!!'
          return
        }
        if (line.startsWith '[info] Available formats for') {
          println line
        }
        if (line.split(/\s/).first() == 'ID') {
          if (urlNum > 0) {
            report()
            reset()
          }
          ++urlNum
          // println "Checking formats for URL No. $urlNum"
        }
        if (line.contains('audio only')) {
          // println ">> ! $line"
          if (line ==~ /.*\[en.*].*/) {
            audioFormats << line //.split(/%s+/) //.first()
          } else {
            // println ">> x $line"
          }
        }
        if (line.contains('video only')) {
          if (line ==~ videoRegex) {
            videoFormats << line
          }
        }
      }
    }
    report()
  }

  @TypeChecked
  final void report() {
    // println "${audioFormats.size()} EN formats found"
    // println audioFormats.join('\n')
    // println '='*79
    // println "${videoFormats.size()} video formats found"
    // println videoFormats.join('\n')
    // println '='*79

    String avArgument = ''
    if (audioFormats.size()) {
      final String targetAudioFormat = audioFormats.last()
      avArgument = targetAudioFormat.split(/\s+/).first()
      // println "Target audio argument: $avArgument"

      if (videoFormats.size()) {
        final String targetVideoFormat = videoFormats.first()
        final String videoArg = targetVideoFormat.split(/\s+/).first()
        // println "Target video argument: $videoArg"
        avArgument += "+$videoArg"
      } else {
        println 'Video format not found'
      }
      printf 'Video %3d: -f%s%n', urlNum, avArgument
    }
  }


  @TypeChecked
  void reset() {
    audioFormats = []
    videoFormats = []
  }
}
