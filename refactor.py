import os
import re

directory = r'e:/e-commerce platform/e-commerce platform/backend_dto_objectmapper_final/src/main/java/com/sliit/ecommerce/service'

for filename in os.listdir(directory):
    if filename.endswith(".java"):
        filepath = os.path.join(directory, filename)
        with open(filepath, 'r', encoding='utf-8') as f:
            content = f.read()
        
        if 'private final ModelMapper modelMapper;' in content:
            # 1. Add import
            if 'import com.sliit.ecommerce.config.ModelMapperConfig;' not in content:
                content = content.replace('import org.modelmapper.ModelMapper;', 
                    'import org.modelmapper.ModelMapper;\nimport com.sliit.ecommerce.config.ModelMapperConfig;')
            
            # 2. Replace field definition
            content = content.replace('private final ModelMapper modelMapper;', 
                                      'private final ModelMapper modelMapper = ModelMapperConfig.getInstance();')
            
            # 3. Remove from constructor params (with preceding comma and space)
            content = re.sub(r',\s*ModelMapper\s+modelMapper', '', content)
            # What if it's the first param? (no preceding comma)
            content = re.sub(r'ModelMapper\s+modelMapper\s*,', '', content)
            # What if it's the only param?
            content = re.sub(r'\(\s*ModelMapper\s+modelMapper\s*\)', '()', content)
            
            # 4. Remove assignment in constructor body
            content = re.sub(r'this\.modelMapper\s*=\s*modelMapper;\s*', '', content)
            
            with open(filepath, 'w', encoding='utf-8') as f:
                f.write(content)
            print(f"Updated {filename}")

