# UML Diagrams for Voice Automation Hub

This folder contains UML diagrams for the Voice Automation Hub project in PlantUML format.

## 📊 Available Diagrams

1. **Class_Diagram.puml** - Complete class diagram showing all classes, interfaces, and relationships
2. **Sequence_Diagram.puml** - Sequence diagrams for command execution flows
3. **Component_Diagram.puml** - System component architecture
4. **Use_Case_Diagram.puml** - User use cases and interactions
5. **Architecture_Diagram.puml** - Interpreter with Shared Repository architecture

> `Architecture Diagram.png` was exported from the old version and is out of date. Re-export it from `Architecture_Diagram.puml`.

## 🚀 How to Open Diagrams

**See [HOW_TO_OPEN.md](./HOW_TO_OPEN.md) for complete instructions!**

### Quick Methods:

1. **Online (Easiest - No Installation):**
   - Visit: http://www.plantuml.com/plantuml/uml/
   - Copy content from `.puml` file
   - Paste and view instantly

2. **StarUML (Professional Editing):**
   - Install StarUML: http://staruml.io/download
   - Install PlantUML plugin
   - Import `.puml` files

3. **VS Code (For Developers):**
   - Install "PlantUML" extension
   - Open `.puml` file
   - Press `Alt+D` to preview

**For detailed instructions, see [HOW_TO_OPEN.md](./HOW_TO_OPEN.md)**

## 📝 Diagram Descriptions

### Class Diagram
Shows the complete class structure including:
- **Interpreter Pattern**: CommandExpression, DeviceCommandExpression, InterpretationContext, CommandParser
- **Composite Pattern**: CompositeCommandExpression, SceneExpression
- **Visitor Pattern**: Device.accept(), DeviceVisitor, validation / execution / state visitors
- **Shared Repository + Singleton**: DeviceRepository, SceneRepository, CommandHistoryRepository (Spring singleton beans)
- All relationships and dependencies

### Sequence Diagram
Illustrates the flow of:
- Voice command processing
- Text command processing
- Device status checking
- Command execution flow

### Component Diagram
Shows system architecture:
- Frontend components
- Backend components
- Design pattern implementations
- External services
- Communication flows

### Use Case Diagram
Documents user interactions:
- Voice command use cases
- Text command use cases
- Device control use cases
- History viewing use cases
- System management use cases

## 🛠️ Tools for Viewing PlantUML

### Online Viewers
- **PlantUML Online Server**: http://www.plantuml.com/plantuml/uml/
- **PlantText**: https://www.planttext.com/
- **PlantUML Web Server**: http://www.plantuml.com/plantuml/

### Desktop Tools
- **Visual Studio Code**: Install "PlantUML" extension
- **IntelliJ IDEA**: Built-in PlantUML support
- **Eclipse**: PlantUML plugin available
- **Atom**: PlantUML package available

### Command Line
```bash
# Install PlantUML
# Windows: choco install plantuml
# Mac: brew install plantuml
# Linux: apt-get install plantuml

# Generate PNG
plantuml Class_Diagram.puml

# Generate SVG
plantuml -tsvg Class_Diagram.puml
```

## 📋 Diagram Details

### Class Diagram Features
- All classes with attributes and methods
- Interface implementations
- Inheritance relationships
- Composition relationships
- Dependency relationships
- Pattern annotations

### Sequence Diagram Features
- Actor and participant identification
- Message flows
- Activation boxes
- Return messages
- Notes and annotations

### Component Diagram Features
- Component grouping
- Interface definitions
- Dependency relationships
- Notes explaining patterns

### Use Case Diagram Features
- Actor definition
- Use case grouping
- Include relationships
- Extend relationships
- Notes and descriptions

## 🔄 Updating Diagrams

When code changes:
1. Update the corresponding `.puml` file
2. Regenerate images if needed
3. Update this README if structure changes

## 📚 PlantUML Syntax Reference

- **Classes**: `class ClassName { }`
- **Interfaces**: `interface InterfaceName { }`
- **Relationships**: `<|--` (inheritance), `*--` (composition), `..>` (dependency)
- **Packages**: `package PackageName { }`
- **Notes**: `note right/left of Class`

## 🎯 Pattern Visualization

The diagrams clearly show:
- ✅ **Interpreter Pattern**: CommandExpression hierarchy
- ✅ **Composite Pattern**: CompositeCommandExpression tree
- ✅ **Visitor Pattern**: DeviceVisitor with three concrete visitors
- ✅ **Singleton Pattern**: Spring-managed singleton beans
- ✅ **Repository Pattern**: Data persistence

## 📖 Additional Resources

- [PlantUML Documentation](https://plantuml.com/)
- [StarUML Documentation](http://staruml.io/docs/)
- [UML Notation Guide](https://www.uml-diagrams.org/)

---

**Note**: All diagrams are in PlantUML format (.puml) which is a text-based UML diagramming language. This makes them version-control friendly and easy to edit.
