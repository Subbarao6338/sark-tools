import 'package:flutter/material.dart';

void main() => runApp(const SarkSystemToolsApp());

class SarkSystemToolsApp extends StatefulWidget {
  const SarkSystemToolsApp({super.key});

  @override
  State<SarkSystemToolsApp> createState() => _SarkSystemToolsAppState();
}

class _SarkSystemToolsAppState extends State<SarkSystemToolsApp> {
  int _tab = 1;
  bool _telugu = false;

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Sark System Tools',
      theme: ThemeData(colorSchemeSeed: Colors.indigo, useMaterial3: true),
      home: Scaffold(
        appBar: AppBar(title: Text(_telugu ? 'సార్క్ సిస్టమ్ టూల్స్' : 'Sark System Tools')),
        body: _tab == 2
            ? SwitchListTile(
                title: Text(_telugu ? 'భాష: తెలుగు' : 'Language: English'),
                value: _telugu,
                onChanged: (v) => setState(() => _telugu = v),
              )
            : ListView(
                padding: const EdgeInsets.all(16),
                children: [
                  Card(
                    child: ListTile(
                      title: Text(_telugu ? 'అనుమతుల కేంద్రం' : 'Permission Center'),
                      subtitle: Text(_telugu
                          ? 'నెట్‌వర్క్ లేకుండా స్థానిక సహాయకుడు (sark_sys_helper)'
                          : 'Zero-network allow-listed helper (sark_sys_helper)'),
                    ),
                  ),
                ],
              ),
        bottomNavigationBar: NavigationBar(
          selectedIndex: _tab,
          onDestinationSelected: (i) => setState(() => _tab = i),
          destinations: [
            NavigationDestination(
              icon: const Icon(Icons.favorite),
              label: _telugu ? 'ఇష్టమైనవి' : 'Favorites',
            ),
            NavigationDestination(
              icon: const Icon(Icons.build),
              label: _telugu ? 'టూల్స్' : 'Tools',
            ),
            NavigationDestination(
              icon: const Icon(Icons.settings),
              label: _telugu ? 'సెట్టింగ్‌లు' : 'Settings',
            ),
          ],
        ),
      ),
    );
  }
}
