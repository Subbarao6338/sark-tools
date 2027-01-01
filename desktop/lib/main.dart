import 'package:flutter/material.dart';

void main() => runApp(const SarkToolsDesktopApp());

class SarkToolsDesktopApp extends StatefulWidget {
  const SarkToolsDesktopApp({super.key});

  @override
  State<SarkToolsDesktopApp> createState() => _SarkToolsDesktopAppState();
}

class _SarkToolsDesktopAppState extends State<SarkToolsDesktopApp> {
  int _tab = 1;
  bool _telugu = false;
  final Set<String> _favorites = <String>{'unit_converter'};

  static const _tools = <(String, String, String)>[
    ('unit_converter', 'Unit Converter', 'యూనిట్ కన్వర్టర్'),
    ('temperature_converter', 'Temperature Converter', 'ఉష్ణోగ్రత కన్వర్టర్'),
    ('emi_calculator', 'EMI Calculator', 'EMI క్యాలిక్యులేటర్'),
    ('base64', 'Base64 Encode / Decode', 'Base64 ఎన్‌కోడ్ / డీకోడ్'),
    ('sha256_hash', 'SHA-256 Hash', 'SHA-256 హాష్'),
    ('date_calculator', 'Date Calculator', 'తేదీ క్యాలిక్యులేటర్'),
  ];

  @override
  Widget build(BuildContext context) {
    final visible = _tab == 0
        ? _tools.where((t) => _favorites.contains(t.$1)).toList()
        : _tools;

    return MaterialApp(
      title: 'Sark Tools',
      theme: ThemeData(colorSchemeSeed: Colors.teal, useMaterial3: true),
      home: Scaffold(
        appBar: AppBar(title: Text(_telugu ? 'సార్క్ టూల్స్' : 'Sark Tools')),
        body: _tab == 2
            ? SwitchListTile(
                title: Text(_telugu ? 'భాష: తెలుగు' : 'Language: English'),
                subtitle: Text(_telugu ? 'ఆంగ్లం/తెలుగు మాత్రమే' : 'English and Telugu only'),
                value: _telugu,
                onChanged: (v) => setState(() => _telugu = v),
              )
            : ListView.builder(
                itemCount: visible.length,
                itemBuilder: (context, index) {
                  final tool = visible[index];
                  final fav = _favorites.contains(tool.$1);
                  return ListTile(
                    title: Text(_telugu ? tool.$3 : tool.$2),
                    subtitle: Text(tool.$1),
                    trailing: IconButton(
                      icon: Icon(fav ? Icons.favorite : Icons.favorite_border),
                      onPressed: () => setState(() {
                        if (fav) {
                          _favorites.remove(tool.$1);
                        } else {
                          _favorites.add(tool.$1);
                        }
                      }),
                    ),
                  );
                },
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
