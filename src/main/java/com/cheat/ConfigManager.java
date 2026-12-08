// В классе ConfigData добавь:
boolean chestEspEnabled; float chestEspRange;
boolean xrayEnabled; float xrayRange;
boolean showDiamond, showGold, showIron, showCoal, showRedstone, showLapis, showEmerald, showDebris;

// В методе save() добавь:
data.chestEspEnabled = CheatClient.chestEspEnabled;
data.chestEspRange = CheatClient.chestEspRange;
data.xrayEnabled = CheatClient.xrayEnabled;
data.xrayRange = CheatClient.xrayRange;
data.showDiamond = CheatClient.showDiamond;
data.showGold = CheatClient.showGold;
data.showIron = CheatClient.showIron;
data.showCoal = CheatClient.showCoal;
data.showRedstone = CheatClient.showRedstone;
data.showLapis = CheatClient.showLapis;
data.showEmerald = CheatClient.showEmerald;
data.showDebris = CheatClient.showDebris;

// В методе load() добавь:
CheatClient.chestEspEnabled = data.chestEspEnabled;
CheatClient.chestEspRange = data.chestEspRange;
CheatClient.xrayEnabled = data.xrayEnabled;
CheatClient.xrayRange = data.xrayRange;
CheatClient.showDiamond = data.showDiamond;
CheatClient.showGold = data.showGold;
CheatClient.showIron = data.showIron;
CheatClient.showCoal = data.showCoal;
CheatClient.showRedstone = data.showRedstone;
CheatClient.showLapis = data.showLapis;
CheatClient.showEmerald = data.showEmerald;
CheatClient.showDebris = data.showDebris;
