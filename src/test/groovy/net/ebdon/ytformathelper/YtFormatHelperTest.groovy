package net.ebdon.ytformathelper

import org.junit.jupiter.api.Test
import groovy.transform.TypeChecked

/**
 * Test YtFormatHelper
 */
class YtFormatHelperTest {
  private final String firstFormat = 'tape'
  private final String lastFormat  = 'vinyl'

  private final List<String> formatLines =
    [
      "$firstFormat first",
      "$lastFormat last",
    ]

  @Test
  void runCallsReport() {
    final YtFormatHelper app = new YtFormatHelper()
    app.metaClass.methodCalled = false
    app.metaClass.report = { methodCalled = true }
    app.line = null
    app.run()
    assert app.methodCalled
  }

  @Test
  @TypeChecked
  void resetDiscardsFormats() {
    final YtFormatHelper app = new YtFormatHelper()
    app.audioFormats = ['January','February','March',]
    app.videoFormats = ['autumn','summer','winter',]
    app.reset()
    assert app.audioFormats.empty
    assert app.videoFormats.empty
  }

  @Test
  void moveToNextUrlSkipsAtStart() {
    final YtFormatHelper app = new YtFormatHelper()

    app.metaClass.reportCalled = false
    app.metaClass.resetCalled  = false

    app.metaClass.report       = { reportCalled = true }
    app.metaClass.resetCalled  = { resetCalled  = true }

    app.moveToNextUrl()
    assert !app.reportCalled && !app.resetCalled
    assert app.urlNum == 1
  }

  @Test
  void reportAndResetOnUrlChange() {
    final YtFormatHelper app = new YtFormatHelper()

    app.metaClass.reportCalled = false
    app.metaClass.resetCalled  = false

    app.metaClass.report = { reportCalled = true }
    app.metaClass.reset  = { resetCalled  = true }

    app.urlNum = 1
    app.moveToNextUrl()
    assert app.reportCalled && app.resetCalled
    assert app.urlNum == 2
  }

  @Test
  @TypeChecked
  void processAudioFormat() {
    final YtFormatHelper app = new YtFormatHelper()
    app.line = '[en-76] 7 IPS'
    app.processAudioFormat()
    assert !app.audioFormats.empty
  }

  @Test
  @TypeChecked
  void processVideoFormat() {
    final YtFormatHelper app = new YtFormatHelper()
    app.line = 'video only 720p'
    app.processVideoFormat()
    assert !app.videoFormats.empty
  }

  @Test
  @TypeChecked
  void errorIn() {
    final YtFormatHelper app = new YtFormatHelper()
    app.line = 'ERROR'
    assert app.errorInLine()
    app.line = 'INFO'
    assert !app.errorInLine()
  }

  @Test
  void processAudioFormatCalled() {
    final YtFormatHelper app = new YtFormatHelper()
    app.metaClass.methodCalled = false
    app.line = 'audio only'
    app.metaClass.processAudioFormat = { methodCalled = true }
    app.processLine()
    assert app.methodCalled
  }

  @Test
  void processAudioFormatNotCalled() {
    final YtFormatHelper app = new YtFormatHelper()
    app.metaClass.methodCalled = false
    app.line = 'both audio and video'
    app.metaClass.processAudioFormat = { methodCalled = true }
    app.processLine()
    assert !app.methodCalled
  }

  @Test
  void processVideoFormatCalled() {
    final YtFormatHelper app = new YtFormatHelper()
    app.metaClass.methodCalled = false
    app.line = 'video only'
    app.metaClass.processVideoFormat = { methodCalled = true }
    app.processLine()
    assert app.methodCalled
  }

  @Test
  void processVideoFormatNotCalled() {
    final YtFormatHelper app = new YtFormatHelper()
    app.metaClass.methodCalled = false
    app.line = 'both audio and video'
    app.metaClass.processVideoFormat = { methodCalled = true }
    app.processLine()
    assert !app.methodCalled
  }

  @Test
  void reportCallsReportFormatsFound() {
    final YtFormatHelper app         = new YtFormatHelper()
    app.metaClass.methodCalled       = false
    app.metaClass.reportFormatsFound = { methodCalled = true }
    app.report()
    assert app.methodCalled
  }

  @Test
  void reportGrabsAudioFormat() {
    final YtFormatHelper app = new YtFormatHelper()
    app.metaClass.methodCalled       = false
    app.metaClass.reportFormatsFound = { }
    app.metaClass.grabAudioFormat    = { methodCalled = true }
    app.audioFormats = formatLines
    app.report()
    assert app.methodCalled
  }

  @Test
  void reportGrabsAvFormat() {
    final YtFormatHelper app = new YtFormatHelper()
    app.metaClass.audioMethodCalled       = false
    app.metaClass.videoMethodCalled       = false
    app.metaClass.reportFormatsFound = { }
    app.metaClass.grabAudioFormat    = { audioMethodCalled = true }
    app.metaClass.grabVideoFormat    = { videoMethodCalled = true }
    app.audioFormats = formatLines
    app.videoFormats = formatLines
    app.report()
    assert app.audioMethodCalled && app.videoMethodCalled
  }

  @Test
  @TypeChecked
  void grabAudioFormat() {
    final YtFormatHelper app = new YtFormatHelper()
    app.audioFormats = formatLines
    assert app.grabAudioFormat() == lastFormat
  }

  @Test
  @TypeChecked
  void grabVideoFormat() {
    final YtFormatHelper app = new YtFormatHelper()
    app.videoFormats = formatLines
    assert app.grabVideoFormat() == firstFormat
  }

  @Test
  void reportAudioFormatNotFound() {
    final YtFormatHelper app = new YtFormatHelper()
    app.metaClass.audioMethodCalled        = false
    app.metaClass.warnAudioFormatNotFound  = { audioMethodCalled = true }
    app.report()
    assert app.audioMethodCalled
  }

  @Test
  void reportVideoFormatNotFound() {
    final YtFormatHelper app = new YtFormatHelper()
    app.metaClass.videoMethodCalled        = false
    app.metaClass.grabAudioCalled          = false
    app.metaClass.warnVideoFormatNotFound  = { videoMethodCalled = true }
    app.metaClass.grabAudioFormat          = { grabAudioCalled = true }
    app.audioFormats = formatLines
    app.report()
    assert app.grabAudioCalled && app.videoMethodCalled
  }

  @Test
  @TypeChecked
  void processAudioFormatMatched() {
    final YtFormatHelper app = new YtFormatHelper()
    app.line = 'audio only [en]'
    app.processAudioFormat()
    assert app.audioFormats.size() == 1
    assert app.audioFormats.first() == app.line
  }

  @Test
  @TypeChecked
  void processAudioFormatNotMatched() {
    final YtFormatHelper app = new YtFormatHelper()
    app.line = 'audio only [de]'
    app.processAudioFormat()
    assert app.audioFormats.empty
  }
}
