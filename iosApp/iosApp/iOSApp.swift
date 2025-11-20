import SwiftUI

@main
struct iOSApp: App {

    init(){
        MainViewControllerKt.doInit()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}