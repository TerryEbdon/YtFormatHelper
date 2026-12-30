package net.ebdon.ytformathelper

import org.junit.jupiter.api.Test
import groovy.transform.TypeChecked
import groovy.transform.TypeCheckingMode

/**
 * Test YtFormatHelper
 */
@TypeChecked
class YtFormatHelperTest {
  @Test
  void resetDiscardsFormats() {
    final YtFormatHelper app = new YtFormatHelper()
    app.audioFormats = ['January','February','March',]
    app.videoFormats = ['autumn','summer','winter',]
    app.reset()
    assert app.audioFormats.empty
    assert app.videoFormats.empty
  }

  @Test
  void processAudioFormat() {
    final YtFormatHelper app = new YtFormatHelper()
    app.line = '[en-76] 7 IPS'
    app.processAudioFormat()
    assert !app.audioFormats.empty
  }

  @Test
  void processVideoFormat() {
    final YtFormatHelper app = new YtFormatHelper()
    app.line = 'video only 720p'
    app.processVideoFormat()
    assert !app.videoFormats.empty
  }

  @Test
  void errorIn() {
    final YtFormatHelper app = new YtFormatHelper()
    app.line = 'ERROR'
    assert app.errorInLine()
    app.line = 'INFO'
    assert !app.errorInLine()
  }

  @Test
  @TypeChecked(TypeCheckingMode.SKIP)
  void processAudioFormatCalled() {
    final YtFormatHelper app = new YtFormatHelper()
    app.metaClass.methodCalled = false
    app.line = 'audio only'
    app.metaClass.processAudioFormat = { methodCalled = true }
    app.processLine()
    assert app.methodCalled
  }

  @Test
  @TypeChecked(TypeCheckingMode.SKIP)
  void processAudioFormatNotCalled() {
    final YtFormatHelper app = new YtFormatHelper()
    app.metaClass.methodCalled = false
    app.line = 'both audio and video'
    app.metaClass.processAudioFormat = { methodCalled = true }
    app.processLine()
    assert !app.methodCalled
  }

  @Test
  @TypeChecked(TypeCheckingMode.SKIP)
  void processVideoFormatCalled() {
    final YtFormatHelper app = new YtFormatHelper()
    app.metaClass.methodCalled = false
    app.line = 'video only'
    app.metaClass.processVideoFormat = { methodCalled = true }
    app.processLine()
    assert app.methodCalled
  }

  @Test
  @TypeChecked(TypeCheckingMode.SKIP)
  void processVideoFormatNotCalled() {
    final YtFormatHelper app = new YtFormatHelper()
    app.metaClass.methodCalled = false
    app.line = 'both audio and video'
    app.metaClass.processVideoFormat = { methodCalled = true }
    app.processLine()
    assert !app.methodCalled
  }
}
